package com.caiodalnegro.pousada.service;

import java.time.Clock;
import java.time.LocalDate;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.authentication.InsufficientAuthenticationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.caiodalnegro.pousada.dto.AcomodacaoResponse;
import com.caiodalnegro.pousada.dto.PaginaResponse;
import com.caiodalnegro.pousada.dto.ReservaRequest;
import com.caiodalnegro.pousada.dto.ReservaResponse;
import com.caiodalnegro.pousada.entity.Acomodacao;
import com.caiodalnegro.pousada.entity.Funcionario;
import com.caiodalnegro.pousada.entity.Hospede;
import com.caiodalnegro.pousada.entity.Reserva;
import com.caiodalnegro.pousada.entity.SituacaoAcomodacao;
import com.caiodalnegro.pousada.entity.StatusReserva;
import com.caiodalnegro.pousada.exception.ConflitoException;
import com.caiodalnegro.pousada.exception.DadosInvalidosException;
import com.caiodalnegro.pousada.exception.RecursoNaoEncontradoException;
import com.caiodalnegro.pousada.repository.AcomodacaoRepository;
import com.caiodalnegro.pousada.repository.FuncionarioRepository;
import com.caiodalnegro.pousada.repository.HospedeRepository;
import com.caiodalnegro.pousada.repository.ReservaRepository;

/** Regras das reservas, da criação ao check-out ou cancelamento. */
@Service
public class ReservaService {

	// Limites usados quando o filtro de período não é informado.
	private static final LocalDate DATA_MINIMA = LocalDate.of(1900, 1, 1);
	private static final LocalDate DATA_MAXIMA = LocalDate.of(9999, 12, 31);

	private final ReservaRepository reservaRepository;
	private final AcomodacaoRepository acomodacaoRepository;
	private final HospedeRepository hospedeRepository;
	private final FuncionarioRepository funcionarioRepository;
	private final Clock relogio;

	public ReservaService(ReservaRepository reservaRepository, AcomodacaoRepository acomodacaoRepository,
			HospedeRepository hospedeRepository, FuncionarioRepository funcionarioRepository, Clock relogio) {
		this.reservaRepository = reservaRepository;
		this.acomodacaoRepository = acomodacaoRepository;
		this.hospedeRepository = hospedeRepository;
		this.funcionarioRepository = funcionarioRepository;
		this.relogio = relogio;
	}

	public List<AcomodacaoResponse> listarDisponiveis(LocalDate entrada, LocalDate saida, int hospedes) {
		validarPeriodo(entrada, saida);
		return acomodacaoRepository
				.buscarDisponiveis(SituacaoAcomodacao.ATIVA, hospedes, StatusReserva.EM_ABERTO, entrada, saida)
				.stream()
				.map(AcomodacaoResponse::de)
				.toList();
	}

	/** Lista as reservas que têm ao menos um dia no período, contando os dias de entrada e de saída. */
	@Transactional(readOnly = true)
	public PaginaResponse<ReservaResponse> listar(StatusReserva status, LocalDate de, LocalDate ate, int pagina,
			int tamanho) {
		Set<StatusReserva> filtroStatus = status == null ? EnumSet.allOf(StatusReserva.class) : Set.of(status);
		LocalDate inicio = de == null ? DATA_MINIMA : de;
		LocalDate fim = ate == null ? DATA_MAXIMA : ate;
		if (inicio.isAfter(fim)) {
			throw new DadosInvalidosException("O início do período deve ser anterior ao fim.");
		}

		Pageable pageable = PageRequest.of(pagina, tamanho, Sort.by("dataEntrada", "id"));
		return PaginaResponse.de(reservaRepository
				.findByStatusInAndDataEntradaLessThanEqualAndDataSaidaGreaterThanEqual(filtroStatus, fim, inicio,
						pageable)
				.map(ReservaResponse::de));
	}

	// A transação mantém a conexão aberta para carregar o hóspede e a acomodação.
	@Transactional(readOnly = true)
	public ReservaResponse buscar(Long id) {
		return ReservaResponse.de(reservaRepository.findById(id).orElseThrow(this::naoEncontrada));
	}

	@Transactional
	public ReservaResponse criar(ReservaRequest request, Long funcionarioId) {
		validarPeriodo(request.dataEntrada(), request.dataSaida());

		// O bloqueio faz pedidos simultâneos para a mesma acomodação esperarem a vez,
		// então a conferência das datas abaixo já enxerga a reserva do pedido anterior.
		Acomodacao acomodacao = acomodacaoRepository.findWithLockById(request.acomodacaoId())
				.orElseThrow(() -> new RecursoNaoEncontradoException("Acomodação não encontrada."));
		Hospede hospede = hospedeRepository.findById(request.hospedeId())
				.orElseThrow(() -> new RecursoNaoEncontradoException("Hóspede não encontrado."));
		// O token pode ser anterior à desativação da conta.
		Funcionario funcionario = funcionarioRepository.findById(funcionarioId)
				.filter(Funcionario::isAtivo)
				.orElseThrow(() -> new InsufficientAuthenticationException("Conta indisponível"));

		if (acomodacao.getSituacao() != SituacaoAcomodacao.ATIVA) {
			throw new ConflitoException("A acomodação não está disponível para reservas.");
		}
		if (request.quantidadeHospedes() > acomodacao.getCapacidade()) {
			throw new DadosInvalidosException(
					"A acomodação comporta no máximo " + acomodacao.getCapacidade() + " hóspede(s).");
		}
		if (reservaRepository.existsByAcomodacaoIdAndStatusInAndDataEntradaBeforeAndDataSaidaAfter(
				acomodacao.getId(), StatusReserva.EM_ABERTO, request.dataSaida(), request.dataEntrada())) {
			throw new ConflitoException("A acomodação já está reservada neste período.");
		}

		return ReservaResponse.de(reservaRepository.save(new Reserva(acomodacao, hospede, funcionario,
				request.dataEntrada(), request.dataSaida(), request.quantidadeHospedes(), request.observacoes())));
	}

	@Transactional
	public ReservaResponse fazerCheckin(Long id) {
		Reserva reserva = buscarParaAlterar(id);
		exigirStatus(reserva, StatusReserva.CONFIRMADA, "O check-in exige uma reserva confirmada.");

		LocalDate hoje = LocalDate.now(relogio);
		if (hoje.isBefore(reserva.getDataEntrada()) || !hoje.isBefore(reserva.getDataSaida())) {
			throw new ConflitoException("O check-in só é permitido do dia da entrada até a véspera da saída.");
		}
		if (reservaRepository.existsByAcomodacaoIdAndStatusIn(reserva.getAcomodacao().getId(),
				Set.of(StatusReserva.HOSPEDADA))) {
			throw new ConflitoException("O hóspede anterior ainda não fez o check-out.");
		}

		reserva.registrarCheckin(relogio.instant());
		return ReservaResponse.de(reserva);
	}

	/** Pode ser antecipado: uma reserva finalizada deixa de ocupar as datas restantes. */
	@Transactional
	public ReservaResponse fazerCheckout(Long id) {
		Reserva reserva = buscarParaAlterar(id);
		exigirStatus(reserva, StatusReserva.HOSPEDADA, "O check-out exige um check-in anterior.");
		reserva.registrarCheckout(relogio.instant());
		return ReservaResponse.de(reserva);
	}

	@Transactional
	public ReservaResponse cancelar(Long id, String motivo) {
		Reserva reserva = buscarParaAlterar(id);
		exigirStatus(reserva, StatusReserva.CONFIRMADA, "Só é possível cancelar antes do check-in.");
		reserva.cancelar(motivo, relogio.instant());
		return ReservaResponse.de(reserva);
	}

	private void validarPeriodo(LocalDate entrada, LocalDate saida) {
		if (entrada.isBefore(LocalDate.now(relogio))) {
			throw new DadosInvalidosException("A data de entrada não pode estar no passado.");
		}
		if (!saida.isAfter(entrada)) {
			throw new DadosInvalidosException("A data de saída deve ser posterior à de entrada.");
		}
	}

	private Reserva buscarParaAlterar(Long id) {
		return reservaRepository.findWithLockById(id).orElseThrow(this::naoEncontrada);
	}

	private void exigirStatus(Reserva reserva, StatusReserva esperado, String mensagem) {
		if (reserva.getStatus() != esperado) {
			throw new ConflitoException(mensagem);
		}
	}

	private RecursoNaoEncontradoException naoEncontrada() {
		return new RecursoNaoEncontradoException("Reserva não encontrada.");
	}

}

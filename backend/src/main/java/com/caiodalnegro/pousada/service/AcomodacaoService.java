package com.caiodalnegro.pousada.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.caiodalnegro.pousada.dto.AcomodacaoRequest;
import com.caiodalnegro.pousada.dto.AcomodacaoResponse;
import com.caiodalnegro.pousada.entity.Acomodacao;
import com.caiodalnegro.pousada.entity.SituacaoAcomodacao;
import com.caiodalnegro.pousada.entity.StatusReserva;
import com.caiodalnegro.pousada.exception.ConflitoException;
import com.caiodalnegro.pousada.exception.RecursoNaoEncontradoException;
import com.caiodalnegro.pousada.repository.AcomodacaoRepository;
import com.caiodalnegro.pousada.repository.ReservaRepository;

/** Regras de cadastro e consulta das acomodações. */
@Service
public class AcomodacaoService {

	// Regras de negócio são implementadas no Service, que é chamado pelo Controller. O Service chama o Repository para acessar o banco de dados.
	private final AcomodacaoRepository acomodacaoRepository;
	private final ReservaRepository reservaRepository;

	// Construtor para injeção de dependência do repositório.
	public AcomodacaoService(AcomodacaoRepository acomodacaoRepository, ReservaRepository reservaRepository) {
		this.acomodacaoRepository = acomodacaoRepository;
		this.reservaRepository = reservaRepository;
	}

	// Listagem de acomodações ativas, para uso do cliente.
	public List<AcomodacaoResponse> listarAtivas() {
		return acomodacaoRepository.findBySituacaoOrderByNome(SituacaoAcomodacao.ATIVA).stream()
				.map(AcomodacaoResponse::de)
				.toList();
	}

	// Listagem de todas as acomodações, para uso do administrador.
	public List<AcomodacaoResponse> listarTodas() {
		return acomodacaoRepository.findAllByOrderByNome().stream()
				.map(AcomodacaoResponse::de)
				.toList();
	}

	// Busca de acomodação ativa por ID, para uso do cliente.
	public AcomodacaoResponse buscarAtiva(Long id) {
		return acomodacaoRepository.findByIdAndSituacao(id, SituacaoAcomodacao.ATIVA)
				.map(AcomodacaoResponse::de)
				.orElseThrow(this::naoEncontrada);
	}

	// Busca de acomodação por ID, para uso do administrador.
	@Transactional // TRANSACTIONAL garante que a entidade retornada pelo findById() seja gerenciada pelo Hibernate, permitindo alterações sem precisar de save().
	public AcomodacaoResponse criar(AcomodacaoRequest request) {
		validarNomeDisponivel(request.nome(), null);
		Acomodacao acomodacao = new Acomodacao(request.nome(), request.descricao(), request.fotoUrl(),
				request.capacidade(), request.valorDiaria(), request.horarioCheckin(), request.horarioCheckout(),
				request.situacao());
		return AcomodacaoResponse.de(acomodacaoRepository.save(acomodacao));
	}

	// Dentro da transação, o Hibernate grava as alterações da entidade sem precisar de save().
	@Transactional
	public AcomodacaoResponse atualizar(Long id, AcomodacaoRequest request) {
		Acomodacao acomodacao = buscarParaAlterar(id);
		validarNomeDisponivel(request.nome(), id);
		if (request.situacao() == SituacaoAcomodacao.INATIVA) {
			validarSemReservasEmAberto(id);
		}
		acomodacao.atualizar(request.nome(), request.descricao(), request.fotoUrl(), request.capacidade(),
				request.valorDiaria(), request.horarioCheckin(), request.horarioCheckout(), request.situacao());
		return AcomodacaoResponse.de(acomodacao);
	}

	// Dentro da transação, o Hibernate grava as alterações da entidade sem precisar de save().
	@Transactional
	public void desativar(Long id) {
		Acomodacao acomodacao = buscarParaAlterar(id);
		validarSemReservasEmAberto(id);
		acomodacao.desativar();
	}

	// Dentro da transação, o Hibernate grava as alterações da entidade sem precisar de save().
	private Acomodacao buscarParaAlterar(Long id) {
		return acomodacaoRepository.findWithLockById(id).orElseThrow(this::naoEncontrada);
	}

	private void validarSemReservasEmAberto(Long id) {
		if (reservaRepository.existsByAcomodacaoIdAndStatusIn(id, StatusReserva.EM_ABERTO)) {
			throw new ConflitoException("Finalize ou cancele as reservas em aberto antes de desativar.");
		}
	}

	// Valida se o nome da acomodação já existe no banco de dados, ignorando a acomodação atual (para permitir atualização sem conflito).
	private void validarNomeDisponivel(String nome, Long idAtual) {
		acomodacaoRepository.findByNome(nome.strip())
				.filter(existente -> !existente.getId().equals(idAtual))
				.ifPresent(existente -> {
					throw new ConflitoException("Já existe uma acomodação com este nome.");
				});
	}

	// Retorna uma exceção de recurso não encontrado com a mensagem padrão.
	private RecursoNaoEncontradoException naoEncontrada() {
		return new RecursoNaoEncontradoException("Acomodação não encontrada.");
	}

}

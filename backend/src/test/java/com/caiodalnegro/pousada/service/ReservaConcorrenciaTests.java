package com.caiodalnegro.pousada.service;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

import com.caiodalnegro.pousada.TestcontainersConfiguration;
import com.caiodalnegro.pousada.dto.ReservaRequest;
import com.caiodalnegro.pousada.entity.Acomodacao;
import com.caiodalnegro.pousada.entity.Funcionario;
import com.caiodalnegro.pousada.entity.Hospede;
import com.caiodalnegro.pousada.entity.Perfil;
import com.caiodalnegro.pousada.entity.SituacaoAcomodacao;
import com.caiodalnegro.pousada.exception.ConflitoException;
import com.caiodalnegro.pousada.repository.AcomodacaoRepository;
import com.caiodalnegro.pousada.repository.FuncionarioRepository;
import com.caiodalnegro.pousada.repository.HospedeRepository;
import com.caiodalnegro.pousada.repository.ReservaRepository;

/**
 * Dispara pedidos simultâneos. Não usa {@code @Transactional}, pois cada pedido precisa da
 * própria transação; por isso os dados são apagados manualmente ao final.
 */
@ActiveProfiles("test")
@Import(TestcontainersConfiguration.class)
@SpringBootTest
@AutoConfigureMockMvc // Mesma configuração dos demais testes, para reaproveitar o contexto do Spring.
class ReservaConcorrenciaTests {

	private static final int PEDIDOS = 5;

	@Autowired
	private ReservaService service;

	@Autowired
	private ReservaRepository repository;

	@Autowired
	private AcomodacaoRepository acomodacaoRepository;

	@Autowired
	private HospedeRepository hospedeRepository;

	@Autowired
	private FuncionarioRepository funcionarioRepository;

	@Autowired
	private Clock relogio;

	private Funcionario funcionario;
	private Hospede hospede;
	private Acomodacao acomodacao;

	@BeforeEach
	void prepararDados() {
		funcionario = funcionarioRepository.save(
				new Funcionario("Simultâneo", "simultaneo@teste.com", "hash", Perfil.RECEPCIONISTA));
		hospede = hospedeRepository.save(new Hospede("Simultâneo", "SIMULT1", "48900000000", null));
		acomodacao = acomodacaoRepository.save(new Acomodacao("Simultâneo", "Descrição", null, 2,
				new BigDecimal("490.00"), LocalTime.of(14, 0), LocalTime.of(10, 0), SituacaoAcomodacao.ATIVA));
	}

	@AfterEach
	void apagarDados() {
		repository.deleteAll(repository.findAll().stream()
				.filter(reserva -> reserva.getAcomodacao().getId().equals(acomodacao.getId()))
				.toList());
		acomodacaoRepository.delete(acomodacao);
		hospedeRepository.delete(hospede);
		funcionarioRepository.delete(funcionario);
	}

	@Test
	@DisplayName("Entre pedidos simultâneos para as mesmas datas, só um é aceito e os demais recebem conflito")
	void pedidosSimultaneos() throws Exception {
		LocalDate entrada = LocalDate.now(relogio).plusDays(1);
		ReservaRequest request = new ReservaRequest(acomodacao.getId(), hospede.getId(), entrada,
				entrada.plusDays(2), 2, null);
		CountDownLatch largada = new CountDownLatch(1);
		List<Future<Boolean>> respostas = new ArrayList<>();
		int aceitos = 0;

		try (ExecutorService executor = Executors.newFixedThreadPool(PEDIDOS)) {
			for (int i = 0; i < PEDIDOS; i++) {
				respostas.add(executor.submit(() -> {
					largada.await();
					try {
						service.criar(request, funcionario.getId());
						return true;
					}
					catch (ConflitoException ex) {
						return false;
					}
				}));
			}
			largada.countDown();
			// Qualquer outra exceção, como um erro do banco, faz o get() falhar.
			for (Future<Boolean> resposta : respostas) {
				if (resposta.get(30, TimeUnit.SECONDS)) {
					aceitos++;
				}
			}
		}

		assertThat(aceitos).isEqualTo(1);
	}

}

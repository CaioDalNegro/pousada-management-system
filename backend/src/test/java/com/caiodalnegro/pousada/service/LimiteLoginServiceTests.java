package com.caiodalnegro.pousada.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.caiodalnegro.pousada.config.LimiteLoginProperties;
import com.caiodalnegro.pousada.exception.LimiteExcedidoException;

/** Não precisa do Spring nem do banco. O relógio é adiantado pelo próprio teste. */
class LimiteLoginServiceTests {

	private static final String ANA = "ana@teste.com";
	private static final String IP = "203.0.113.1";

	private final RelogioManual relogio = new RelogioManual();
	// Por e-mail e IP: 3. Por IP: 6. Por e-mail: 10.
	private final LimiteLoginService service = new LimiteLoginService(
			new LimiteLoginProperties(Duration.ofMinutes(15), 3, 6, 10), relogio);

	@Test
	@DisplayName("Bloqueia ao atingir o limite e informa o tempo que falta")
	void bloqueia() {
		registrar(3, ANA, IP);
		relogio.avancar(Duration.ofMinutes(5));

		assertThatExceptionOfType(LimiteExcedidoException.class)
				.isThrownBy(() -> service.registrar(ANA, IP))
				.satisfies(ex -> assertThat(ex.getEspera()).isEqualTo(Duration.ofMinutes(10)));
	}

	@Test
	@DisplayName("Libera ao fim da janela, mesmo com insistência durante o bloqueio")
	void liberaComOTempo() {
		registrar(3, ANA, IP);
		relogio.avancar(Duration.ofMinutes(14));
		exigirBloqueio(ANA, IP);
		relogio.avancar(Duration.ofMinutes(1));

		registrar(3, ANA, IP);
		exigirBloqueio(ANA, IP);
	}

	@Test
	@DisplayName("Maiúsculas e espaços no e-mail não contornam o limite")
	void emailNormalizado() {
		registrar(3, ANA, IP);
		exigirBloqueio(" ANA@teste.com ", IP);
	}

	@Test
	@DisplayName("Bloquear a Ana em um IP não a impede de entrar por outro")
	void outroIp() {
		registrar(3, ANA, IP);
		assertThatCode(() -> service.registrar(ANA, "203.0.113.2")).doesNotThrowAnyException();
	}

	@Test
	@DisplayName("Trocar de e-mail não contorna o limite do IP")
	void limitePorIp() {
		for (int i = 0; i < 6; i++) {
			service.registrar("pessoa" + i + "@teste.com", IP);
		}
		exigirBloqueio(ANA, IP);
	}

	@Test
	@DisplayName("Trocar de IP não contorna o limite do e-mail")
	void limitePorEmail() {
		for (int i = 0; i < 10; i++) {
			service.registrar(ANA, "203.0.113." + i);
		}
		exigirBloqueio(ANA, "203.0.113.99");
	}

	@Test
	@DisplayName("Acertar a senha esquece os erros da pessoa")
	void sucesso() {
		registrar(2, ANA, IP);
		service.registrar(ANA, IP);
		service.confirmarSucesso(ANA, IP);

		registrar(3, ANA, IP);
		exigirBloqueio(ANA, IP);
	}

	@Test
	@DisplayName("Entrar na própria conta não zera as tentativas feitas contra as outras")
	void sucessoNaoZeraIp() {
		for (int i = 0; i < 5; i++) {
			service.registrar("pessoa" + i + "@teste.com", IP);
		}
		service.registrar(ANA, IP);
		service.confirmarSucesso(ANA, IP);

		service.registrar("pessoa6@teste.com", IP);
		exigirBloqueio("pessoa7@teste.com", IP);
	}

	@Test
	@DisplayName("Uma falha do sistema não conta como tentativa")
	void desfazer() {
		for (int i = 0; i < 20; i++) {
			service.registrar(ANA, IP);
			service.desfazer(ANA, IP);
		}
		registrar(3, ANA, IP);
		exigirBloqueio(ANA, IP);
	}

	@Test
	@DisplayName("Tentativas simultâneas não passam do limite")
	void concorrencia() {
		AtomicInteger aceitas = new AtomicInteger();
		// Ao fechar, espera todas as tarefas terminarem.
		try (var tarefas = Executors.newFixedThreadPool(16)) {
			for (int i = 0; i < 200; i++) {
				tarefas.submit(() -> {
					service.registrar(ANA, IP);
					aceitas.incrementAndGet();
				});
			}
		}
		assertThat(aceitas).hasValue(3);
	}

	private void registrar(int vezes, String email, String ip) {
		for (int i = 0; i < vezes; i++) {
			service.registrar(email, ip);
		}
	}

	private void exigirBloqueio(String email, String ip) {
		assertThatExceptionOfType(LimiteExcedidoException.class).isThrownBy(() -> service.registrar(email, ip));
	}

	private static class RelogioManual extends Clock {

		private Instant agora = Instant.parse("2027-01-10T12:00:00Z");

		private void avancar(Duration tempo) {
			agora = agora.plus(tempo);
		}

		@Override
		public Instant instant() {
			return agora;
		}

		@Override
		public ZoneId getZone() {
			return ZoneOffset.UTC;
		}

		@Override
		public Clock withZone(ZoneId zone) {
			return this;
		}

	}

}

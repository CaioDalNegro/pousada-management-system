package com.caiodalnegro.pousada.service;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

import com.caiodalnegro.pousada.TestcontainersConfiguration;
import com.caiodalnegro.pousada.entity.Funcionario;
import com.caiodalnegro.pousada.entity.Perfil;
import com.caiodalnegro.pousada.exception.ConflitoException;
import com.caiodalnegro.pousada.repository.FuncionarioRepository;

/** Sem {@code @Transactional}, pois cada pedido precisa da própria transação. */
@ActiveProfiles("test")
@Import(TestcontainersConfiguration.class)
@SpringBootTest
@AutoConfigureMockMvc // Mesma configuração dos demais testes, para reaproveitar o contexto do Spring.
class FuncionarioConcorrenciaTests {

	@Autowired
	private FuncionarioService service;

	@Autowired
	private FuncionarioRepository repository;

	private final List<Long> ids = new ArrayList<>();

	@AfterEach
	void apagarDados() {
		repository.deleteAllById(ids);
	}

	@Test
	@DisplayName("Desativar os dois administradores ao mesmo tempo mantém um deles ativo")
	void desativacaoSimultanea() throws Exception {
		for (String email : List.of("admin1@simultaneo.com", "admin2@simultaneo.com")) {
			ids.add(repository.save(new Funcionario("Admin", email, "hash", Perfil.ADMIN)).getId());
		}
		CountDownLatch largada = new CountDownLatch(1);
		List<Future<Boolean>> respostas = new ArrayList<>();
		int desativados = 0;

		try (ExecutorService executor = Executors.newFixedThreadPool(2)) {
			for (Long id : ids) {
				respostas.add(executor.submit(() -> {
					largada.await();
					try {
						service.desativar(id);
						return true;
					}
					catch (ConflitoException ex) {
						return false;
					}
				}));
			}
			largada.countDown();
			for (Future<Boolean> resposta : respostas) {
				if (resposta.get(30, TimeUnit.SECONDS)) {
					desativados++;
				}
			}
		}

		assertThat(desativados).isEqualTo(1);
	}

}

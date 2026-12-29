package com.caiodalnegro.pousada.controller;

import static org.hamcrest.Matchers.matchesPattern;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

import com.caiodalnegro.pousada.TestcontainersConfiguration;
import com.caiodalnegro.pousada.entity.Funcionario;
import com.caiodalnegro.pousada.entity.Perfil;
import com.caiodalnegro.pousada.repository.FuncionarioRepository;
import com.caiodalnegro.pousada.security.TokenService;

/** As contagens não são desfeitas entre os testes, por isso cada um usa o próprio IP e e-mail. */
@ActiveProfiles("test")
@Import(TestcontainersConfiguration.class)
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class LimiteLoginTests {

	private static final String SENHA = "Senha-de-teste-1";

	@Autowired
	private MockMvc mvc;

	@Autowired
	private FuncionarioRepository repository;

	@Autowired
	private PasswordEncoder passwordEncoder;

	@Autowired
	private TokenService tokenService;

	private String senhaHash;

	@BeforeEach
	void prepararHash() {
		senhaHash = passwordEncoder.encode(SENHA);
	}

	@Test
	@DisplayName("Depois de 5 erros, nem a senha certa entra, e a resposta diz quanto esperar")
	void bloqueio() throws Exception {
		cadastrar("bloqueio@teste.com", Perfil.RECEPCIONISTA);
		errarCincoVezes("bloqueio@teste.com", "203.0.113.1");

		login("bloqueio@teste.com", SENHA, "203.0.113.1")
				.andExpect(status().isTooManyRequests())
				.andExpect(header().string("Retry-After", matchesPattern("\\d+")))
				.andExpect(jsonPath("$.detail").value("Muitas tentativas de login. Tente novamente em 15 minutos."));
		// De outro lugar, a pessoa continua entrando.
		login("bloqueio@teste.com", SENHA, "203.0.113.2").andExpect(status().isOk());
	}

	@Test
	@DisplayName("Um e-mail sem cadastro é bloqueado do mesmo jeito, para não revelar quais existem")
	void emailInexistente() throws Exception {
		errarCincoVezes("ninguem-limite@teste.com", "203.0.113.3");
		login("ninguem-limite@teste.com", SENHA, "203.0.113.3").andExpect(status().isTooManyRequests());
	}

	@Test
	@DisplayName("Entrar com sucesso zera os erros")
	void sucessoZera() throws Exception {
		cadastrar("sucesso@teste.com", Perfil.RECEPCIONISTA);
		for (int rodada = 0; rodada < 2; rodada++) {
			for (int i = 0; i < 4; i++) {
				login("sucesso@teste.com", "errada", "203.0.113.4").andExpect(status().isUnauthorized());
			}
			login("sucesso@teste.com", SENHA, "203.0.113.4").andExpect(status().isOk());
		}
	}

	@Test
	@DisplayName("A redefinição de senha pelo administrador libera quem estava bloqueado")
	void redefinicaoLibera() throws Exception {
		Funcionario admin = cadastrar("admin-limite@teste.com", Perfil.ADMIN);
		Funcionario caio = cadastrar("liberado@teste.com", Perfil.RECEPCIONISTA);
		errarCincoVezes("liberado@teste.com", "203.0.113.5");

		mvc.perform(put("/api/funcionarios/" + caio.getId() + "/senha")
				.header("Authorization", "Bearer " + tokenService.gerar(admin).token())
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"novaSenha\": \"Outra-senha-2\"}")).andExpect(status().isNoContent());
		login("liberado@teste.com", "Outra-senha-2", "203.0.113.5").andExpect(status().isOk());
	}

	private Funcionario cadastrar(String email, Perfil perfil) {
		return repository.saveAndFlush(new Funcionario("Teste", email, senhaHash, perfil));
	}

	private void errarCincoVezes(String email, String ip) throws Exception {
		for (int i = 0; i < 5; i++) {
			login(email, "errada", ip).andExpect(status().isUnauthorized());
		}
	}

	private ResultActions login(String email, String senha, String ip) throws Exception {
		return mvc.perform(post("/api/auth/login")
				.with(requisicao -> {
					requisicao.setRemoteAddr(ip);
					return requisicao;
				})
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{"email": "%s", "senha": "%s"}""".formatted(email, senha)));
	}

}

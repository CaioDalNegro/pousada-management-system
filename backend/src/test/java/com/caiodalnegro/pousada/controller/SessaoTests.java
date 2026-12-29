package com.caiodalnegro.pousada.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.cookie;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.transaction.annotation.Transactional;

import com.caiodalnegro.pousada.TestcontainersConfiguration;
import com.caiodalnegro.pousada.entity.Funcionario;
import com.caiodalnegro.pousada.entity.Perfil;
import com.caiodalnegro.pousada.repository.FuncionarioRepository;
import com.caiodalnegro.pousada.repository.SessaoRepository;
import com.caiodalnegro.pousada.security.TokenService;
import com.jayway.jsonpath.JsonPath;

import jakarta.servlet.http.Cookie;

@ActiveProfiles("test")
@Import(TestcontainersConfiguration.class)
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class SessaoTests {

	private static final String SENHA = "Senha-de-teste-1";

	@Autowired
	private MockMvc mvc;

	@Autowired
	private FuncionarioRepository funcionarioRepository;

	@Autowired
	private SessaoRepository sessaoRepository;

	@Autowired
	private PasswordEncoder passwordEncoder;

	@Autowired
	private TokenService tokenService;

	@Autowired
	private JdbcTemplate jdbc;

	private Funcionario ana;
	private String tokenAdmin;

	@BeforeEach
	void prepararDados() {
		ana = funcionarioRepository.saveAndFlush(new Funcionario("Ana", "ana@teste.com",
				passwordEncoder.encode(SENHA), Perfil.RECEPCIONISTA));
		tokenAdmin = tokenService.gerar(funcionarioRepository.saveAndFlush(
				new Funcionario("Admin", "admin@teste.com", "hash", Perfil.ADMIN))).token();
	}

	@Test
	@DisplayName("O cookie do login é protegido e dura 12 horas")
	void cookieProtegido() throws Exception {
		login().andExpect(cookie().httpOnly("sessao", true))
				.andExpect(cookie().secure("sessao", true))
				.andExpect(cookie().sameSite("sessao", "Strict"))
				.andExpect(cookie().path("sessao", "/api/auth"))
				.andExpect(cookie().maxAge("sessao", 12 * 60 * 60));
	}

	@Test
	@DisplayName("O banco guarda somente o hash do token da sessão")
	void bancoGuardaHash() throws Exception {
		Cookie sessao = abrirSessao();
		sessaoRepository.flush();

		assertThat(jdbc.queryForObject("SELECT token_hash FROM sessao WHERE funcionario_id = ?", String.class,
				ana.getId())).hasSize(64).isNotEqualTo(sessao.getValue());
	}

	@Test
	@DisplayName("A renovação devolve um token de acesso que funciona")
	void renovar() throws Exception {
		String resposta = renovar(abrirSessao()).andExpect(status().isOk())
				.andReturn().getResponse().getContentAsString();

		mvc.perform(comToken(get("/api/auth/me"), JsonPath.read(resposta, "$.token"))).andExpect(status().isOk());
	}

	@Test
	@DisplayName("Sem cookie, com cookie falso ou com sessão vencida, a renovação devolve 401")
	void renovacaoRecusada() throws Exception {
		mvc.perform(post("/api/auth/renovacao")).andExpect(status().isUnauthorized());
		renovar(new Cookie("sessao", "falso")).andExpect(status().isUnauthorized());

		Cookie sessao = abrirSessao();
		sessaoRepository.flush();
		jdbc.update("UPDATE sessao SET expira_em = now() - interval '1 minute'");
		renovar(sessao).andExpect(status().isUnauthorized());
	}

	@Test
	@DisplayName("Sair encerra a sessão no servidor e apaga o cookie")
	void logout() throws Exception {
		Cookie sessao = abrirSessao();

		mvc.perform(post("/api/auth/logout").cookie(sessao))
				.andExpect(status().isNoContent())
				.andExpect(cookie().maxAge("sessao", 0));
		renovar(sessao).andExpect(status().isUnauthorized());
		mvc.perform(post("/api/auth/logout")).andExpect(status().isNoContent());
	}

	@Test
	@DisplayName("Um novo login no mesmo navegador encerra a sessão anterior")
	void novoLogin() throws Exception {
		Cookie anterior = abrirSessao();
		Cookie nova = mvc.perform(requisicaoLogin().cookie(anterior)).andReturn().getResponse().getCookie("sessao");

		renovar(anterior).andExpect(status().isUnauthorized());
		renovar(nova).andExpect(status().isOk());
	}

	@Test
	@DisplayName("Desativar a conta encerra as sessões, que não voltam com a reativação")
	void desativacao() throws Exception {
		Cookie sessao = abrirSessao();
		String rota = "/api/funcionarios/" + ana.getId();
		mvc.perform(comToken(post(rota + "/desativacao"), tokenAdmin)).andExpect(status().isOk());
		mvc.perform(comToken(post(rota + "/ativacao"), tokenAdmin)).andExpect(status().isOk());

		renovar(sessao).andExpect(status().isUnauthorized());
	}

	@Test
	@DisplayName("Redefinir a senha encerra todas as sessões do funcionário")
	void redefinicaoDeSenha() throws Exception {
		Cookie sessao = abrirSessao();
		mvc.perform(comToken(put("/api/funcionarios/" + ana.getId() + "/senha"), tokenAdmin)
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"novaSenha\": \"Outra-senha-2\"}")).andExpect(status().isNoContent());

		renovar(sessao).andExpect(status().isUnauthorized());
	}

	@Test
	@DisplayName("Trocar a própria senha mantém só a sessão atual")
	void trocaDaPropriaSenha() throws Exception {
		Cookie outra = abrirSessao();
		Cookie atual = abrirSessao();
		mvc.perform(comToken(put("/api/auth/senha"), tokenService.gerar(ana).token())
				.cookie(atual)
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"senhaAtual\": \"%s\", \"novaSenha\": \"Outra-senha-2\"}".formatted(SENHA)))
				.andExpect(status().isNoContent());

		renovar(atual).andExpect(status().isOk());
		renovar(outra).andExpect(status().isUnauthorized());
	}

	private MockHttpServletRequestBuilder requisicaoLogin() {
		return post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
				.content("{\"email\": \"ana@teste.com\", \"senha\": \"%s\"}".formatted(SENHA));
	}

	private ResultActions login() throws Exception {
		return mvc.perform(requisicaoLogin()).andExpect(status().isOk());
	}

	private Cookie abrirSessao() throws Exception {
		return login().andReturn().getResponse().getCookie("sessao");
	}

	private ResultActions renovar(Cookie sessao) throws Exception {
		return mvc.perform(post("/api/auth/renovacao").cookie(sessao));
	}

	private MockHttpServletRequestBuilder comToken(MockHttpServletRequestBuilder requisicao, String token) {
		return requisicao.header("Authorization", "Bearer " + token);
	}

}

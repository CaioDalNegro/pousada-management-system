package com.caiodalnegro.pousada.controller;

import static org.hamcrest.Matchers.contains;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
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
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.transaction.annotation.Transactional;

import com.caiodalnegro.pousada.TestcontainersConfiguration;
import com.caiodalnegro.pousada.entity.Funcionario;
import com.caiodalnegro.pousada.entity.Perfil;
import com.caiodalnegro.pousada.repository.FuncionarioRepository;
import com.caiodalnegro.pousada.security.TokenService;

@ActiveProfiles("test")
@Import(TestcontainersConfiguration.class)
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class FuncionarioControllerTests {

	private static final String ROTA = "/api/funcionarios";
	private static final String SENHA = "Senha-de-teste-1";
	private static final String NOVA_SENHA = "Outra-senha-2";

	@Autowired
	private MockMvc mvc;

	@Autowired
	private FuncionarioRepository repository;

	@Autowired
	private PasswordEncoder passwordEncoder;

	@Autowired
	private TokenService tokenService;

	private Funcionario bia;
	private String tokenBia;
	private String rotaBia;
	private String rotaAna;
	private String tokenAna;

	@BeforeEach
	void prepararDados() {
		bia = salvar("Bia", "bia@teste.com", Perfil.ADMIN);
		tokenBia = tokenService.gerar(bia).token();
		rotaBia = ROTA + "/" + bia.getId();
		Funcionario ana = salvar("Ana", "ana@teste.com", Perfil.RECEPCIONISTA);
		tokenAna = tokenService.gerar(ana).token();
		rotaAna = ROTA + "/" + ana.getId();
	}

	@Test
	@DisplayName("O funcionário cadastrado consegue entrar, e a senha não aparece na resposta")
	void criar() throws Exception {
		enviar(post(ROTA), criacao("Caio", "Caio@Teste.com", SENHA))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.email").value("caio@teste.com"))
				.andExpect(jsonPath("$.ativo").value(true))
				.andExpect(jsonPath("$.senha").doesNotExist())
				.andExpect(jsonPath("$.senhaHash").doesNotExist());
		login("caio@teste.com", SENHA).andExpect(status().isOk());
	}

	@Test
	@DisplayName("Lista em ordem alfabética, incluindo contas desativadas")
	void listar() throws Exception {
		chamar(post(rotaAna + "/desativacao"), tokenBia).andExpect(status().isOk());
		chamar(get(ROTA), tokenBia)
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[*].nome").value(contains("Ana", "Bia")))
				.andExpect(jsonPath("$[*].ativo").value(contains(false, true)));
	}

	@Test
	@DisplayName("Dados inválidos devolvem 400")
	void dadosInvalidos() throws Exception {
		enviar(post(ROTA), criacao(" ", "malformado", "curta"))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.erros.nome").exists())
				.andExpect(jsonPath("$.erros.email").exists())
				.andExpect(jsonPath("$.erros.senha").exists());
		// 72 caracteres acentuados ultrapassam os 72 bytes do BCrypt.
		enviar(post(ROTA), criacao("Caio", "caio@teste.com", "é".repeat(72))).andExpect(status().isBadRequest());
	}

	@Test
	@DisplayName("E-mail repetido devolve 409, mas o próprio pode ser mantido")
	void emailRepetido() throws Exception {
		enviar(post(ROTA), criacao("Outra", "ANA@teste.com", SENHA)).andExpect(status().isConflict());
		enviar(put(rotaAna), edicao("Ana", "bia@teste.com", "RECEPCIONISTA")).andExpect(status().isConflict());
		enviar(put(rotaAna), edicao("Ana Lima", "ana@teste.com", "RECEPCIONISTA"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.nome").value("Ana Lima"));
	}

	@Test
	@DisplayName("Desativar bloqueia na hora o login e o token já emitido")
	void desativarEReativar() throws Exception {
		chamar(get("/api/hospedes"), tokenAna).andExpect(status().isOk());

		chamar(post(rotaAna + "/desativacao"), tokenBia).andExpect(jsonPath("$.ativo").value(false));
		chamar(get("/api/hospedes"), tokenAna).andExpect(status().isUnauthorized());
		login("ana@teste.com", SENHA).andExpect(status().isUnauthorized());

		chamar(post(rotaAna + "/ativacao"), tokenBia).andExpect(jsonPath("$.ativo").value(true));
		login("ana@teste.com", SENHA).andExpect(status().isOk());
	}

	@Test
	@DisplayName("A troca de perfil vale na hora, sem novo login")
	void trocaDePerfil() throws Exception {
		chamar(get(ROTA), tokenAna).andExpect(status().isForbidden());
		enviar(put(rotaAna), edicao("Ana", "ana@teste.com", "ADMIN")).andExpect(status().isOk());
		chamar(get(ROTA), tokenAna).andExpect(status().isOk());
	}

	@Test
	@DisplayName("O último administrador ativo não pode ser desativado nem rebaixado")
	void ultimoAdministrador() throws Exception {
		chamar(post(rotaBia + "/desativacao"), tokenBia).andExpect(status().isConflict());
		enviar(put(rotaBia), edicao("Bia", "bia@teste.com", "RECEPCIONISTA")).andExpect(status().isConflict());

		salvar("Davi", "davi@teste.com", Perfil.ADMIN);
		enviar(put(rotaBia), edicao("Bia", "bia@teste.com", "RECEPCIONISTA")).andExpect(status().isOk());
	}

	@Test
	@DisplayName("O administrador redefine a senha de outro funcionário")
	void redefinirSenha() throws Exception {
		enviar(put(rotaAna + "/senha"), "{\"novaSenha\": \"%s\"}".formatted(NOVA_SENHA))
				.andExpect(status().isNoContent());
		login("ana@teste.com", SENHA).andExpect(status().isUnauthorized());
		login("ana@teste.com", NOVA_SENHA).andExpect(status().isOk());
	}

	@Test
	@DisplayName("Qualquer funcionário troca a própria senha informando a atual")
	void trocarPropriaSenha() throws Exception {
		trocarSenha("errada").andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.detail").value("A senha atual está incorreta."));
		trocarSenha(SENHA).andExpect(status().isNoContent());
		login("ana@teste.com", NOVA_SENHA).andExpect(status().isOk());
	}

	@Test
	@DisplayName("Id inexistente devolve 404")
	void idInexistente() throws Exception {
		String rota = ROTA + "/999999999";
		chamar(get(rota), tokenBia).andExpect(status().isNotFound());
		chamar(post(rota + "/desativacao"), tokenBia).andExpect(status().isNotFound());
	}

	@Test
	@DisplayName("Recepcionista e público não acessam a gestão de funcionários")
	void acesso() throws Exception {
		chamar(get(rotaBia), tokenAna).andExpect(status().isForbidden());
		chamar(post(ROTA), tokenAna).andExpect(status().isForbidden());
		chamar(put(rotaAna), tokenAna).andExpect(status().isForbidden());
		chamar(put(rotaBia + "/senha"), tokenAna).andExpect(status().isForbidden());
		chamar(post(rotaBia + "/desativacao"), tokenAna).andExpect(status().isForbidden());
		chamar(post(rotaAna + "/ativacao"), tokenAna).andExpect(status().isForbidden());
		mvc.perform(get(ROTA)).andExpect(status().isUnauthorized());
		mvc.perform(put("/api/auth/senha")).andExpect(status().isUnauthorized());
	}

	private Funcionario salvar(String nome, String email, Perfil perfil) {
		return repository.saveAndFlush(new Funcionario(nome, email, passwordEncoder.encode(SENHA), perfil));
	}

	private String criacao(String nome, String email, String senha) {
		return """
				{"nome": "%s", "email": "%s", "senha": "%s", "perfil": "RECEPCIONISTA"}"""
				.formatted(nome, email, senha);
	}

	private String edicao(String nome, String email, String perfil) {
		return """
				{"nome": "%s", "email": "%s", "perfil": "%s"}""".formatted(nome, email, perfil);
	}

	private ResultActions trocarSenha(String atual) throws Exception {
		return chamar(put("/api/auth/senha").contentType(MediaType.APPLICATION_JSON).content("""
				{"senhaAtual": "%s", "novaSenha": "%s"}""".formatted(atual, NOVA_SENHA)), tokenAna);
	}

	private ResultActions login(String email, String senha) throws Exception {
		return mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON).content("""
				{"email": "%s", "senha": "%s"}""".formatted(email, senha)));
	}

	private ResultActions enviar(MockHttpServletRequestBuilder requisicao, String corpo) throws Exception {
		return chamar(requisicao.contentType(MediaType.APPLICATION_JSON).content(corpo), tokenBia);
	}

	private ResultActions chamar(MockHttpServletRequestBuilder requisicao, String token) throws Exception {
		return mvc.perform(requisicao.header("Authorization", "Bearer " + token));
	}

}

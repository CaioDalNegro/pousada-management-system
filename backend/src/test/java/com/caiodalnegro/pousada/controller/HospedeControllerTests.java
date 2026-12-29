package com.caiodalnegro.pousada.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.empty;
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
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.transaction.annotation.Transactional;

import com.caiodalnegro.pousada.TestcontainersConfiguration;
import com.caiodalnegro.pousada.entity.Funcionario;
import com.caiodalnegro.pousada.entity.Hospede;
import com.caiodalnegro.pousada.entity.Perfil;
import com.caiodalnegro.pousada.repository.FuncionarioRepository;
import com.caiodalnegro.pousada.repository.HospedeRepository;
import com.caiodalnegro.pousada.security.TokenService;

@ActiveProfiles("test")
@Import(TestcontainersConfiguration.class)
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class HospedeControllerTests {

	private static final String ROTA = "/api/hospedes";

	@Autowired
	private MockMvc mvc;

	@Autowired
	private HospedeRepository repository;

	@Autowired
	private FuncionarioRepository funcionarioRepository;

	@Autowired
	private TokenService tokenService;

	@Autowired
	private JdbcTemplate jdbc;

	private String token;
	private Long brunoId;
	private Long carlaId;

	@BeforeEach
	void prepararDados() {
		token = tokenService.gerar(funcionarioRepository.saveAndFlush(
				new Funcionario("Ana", "ana@teste.com", "hash", Perfil.RECEPCIONISTA))).token();
		carlaId = repository.saveAndFlush(new Hospede("Carla Dias", "AB-12345", "48911111111", null)).getId();
		brunoId = repository.saveAndFlush(new Hospede("Bruno Reis", "111.222.333-44", "48900000000", null)).getId();
	}

	@Test
	@DisplayName("A lista vem em ordem alfabética e dividida em páginas")
	void listarPaginado() throws Exception {
		consultar(get(ROTA).param("tamanho", "1").param("pagina", "1"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.itens[*].nome").value(contains("Carla Dias")))
				.andExpect(jsonPath("$.totalItens").value(2))
				.andExpect(jsonPath("$.totalPaginas").value(2));
		consultar(get(ROTA).param("tamanho", "101")).andExpect(status().isBadRequest());
		consultar(get(ROTA).param("pagina", "-1")).andExpect(status().isBadRequest());
	}

	@Test
	@DisplayName("Busca por parte do nome ou do documento, com ou sem pontuação")
	void buscarPorTexto() throws Exception {
		for (String busca : new String[] { "bruno", "222.333", "222333" }) {
			consultar(get(ROTA).param("busca", busca))
					.andExpect(status().isOk())
					.andExpect(jsonPath("$.itens[*].nome").value(contains("Bruno Reis")));
		}
		consultar(get(ROTA).param("busca", "ab-123"))
				.andExpect(jsonPath("$.itens[*].nome").value(contains("Carla Dias")));
		// Caracteres especiais do LIKE e textos só com pontuação não podem trazer todos.
		for (String busca : new String[] { "%", "_", "--" }) {
			consultar(get(ROTA).param("busca", busca)).andExpect(jsonPath("$.itens").value(empty()));
		}
	}

	@Test
	@DisplayName("Cadastra um hóspede e grava o documento sem pontuação")
	void criar() throws Exception {
		String local = enviar(post(ROTA), json("Davi", "555.666.777-88", "Davi@Teste.com"))
				.andExpect(status().isCreated())
				.andReturn().getResponse().getHeader("Location");

		consultar(get(local))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.documento").value("55566677788"))
				.andExpect(jsonPath("$.email").value("davi@teste.com"));
	}

	@Test
	@DisplayName("Edita um hóspede mantendo o documento; e-mail vazio vira nulo")
	void atualizar() throws Exception {
		enviar(put(ROTA + "/" + brunoId), json("Bruno Lima", "11122233344", ""))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.email").isEmpty());

		repository.flush();
		assertThat(jdbc.queryForObject("SELECT nome FROM hospede WHERE id = ? AND email IS NULL", String.class,
				brunoId)).isEqualTo("Bruno Lima");
	}

	@Test
	@DisplayName("Documento repetido devolve 409, mesmo com outra pontuação")
	void documentoRepetido() throws Exception {
		enviar(post(ROTA), json("Outro", "11122233344", null))
				.andExpect(status().isConflict())
				.andExpect(jsonPath("$.detail").value("Já existe um hóspede com este documento."));
		enviar(put(ROTA + "/" + carlaId), json("Carla", "111 222 333 44", null)).andExpect(status().isConflict());
	}

	@Test
	@DisplayName("Dados inválidos devolvem 400 com o erro de cada campo")
	void dadosInvalidos() throws Exception {
		enviar(post(ROTA), """
				{"nome": " ", "documento": "-----", "telefone": "abc", "email": "malformado"}""")
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.erros.nome").exists())
				.andExpect(jsonPath("$.erros.documento").exists())
				.andExpect(jsonPath("$.erros.telefone").exists())
				.andExpect(jsonPath("$.erros.email").exists());
	}

	@Test
	@DisplayName("Id inexistente devolve 404")
	void idInexistente() throws Exception {
		String rota = ROTA + "/999999999";
		consultar(get(rota)).andExpect(status().isNotFound());
		enviar(put(rota), json("Davi", "55566677788", null)).andExpect(status().isNotFound());
	}

	@Test
	@DisplayName("Sem token, nenhuma rota de hóspedes é acessível")
	void semToken() throws Exception {
		String corpo = json("Davi", "55566677788", null);
		mvc.perform(get(ROTA)).andExpect(status().isUnauthorized());
		mvc.perform(get(ROTA + "/" + brunoId)).andExpect(status().isUnauthorized());
		mvc.perform(post(ROTA).contentType(MediaType.APPLICATION_JSON).content(corpo))
				.andExpect(status().isUnauthorized());
		mvc.perform(put(ROTA + "/" + brunoId).contentType(MediaType.APPLICATION_JSON).content(corpo))
				.andExpect(status().isUnauthorized());
	}

	private String json(String nome, String documento, String email) {
		return """
				{"nome": "%s", "documento": "%s", "telefone": "(48) 90000-0000", "email": %s}"""
				.formatted(nome, documento, email == null ? "null" : "\"" + email + "\"");
	}

	private ResultActions consultar(MockHttpServletRequestBuilder requisicao) throws Exception {
		return mvc.perform(requisicao.header("Authorization", "Bearer " + token));
	}

	private ResultActions enviar(MockHttpServletRequestBuilder requisicao, String corpo) throws Exception {
		return consultar(requisicao.contentType(MediaType.APPLICATION_JSON).content(corpo));
	}

}

package com.caiodalnegro.pousada.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.time.LocalTime;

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
import com.caiodalnegro.pousada.entity.Acomodacao;
import com.caiodalnegro.pousada.entity.Funcionario;
import com.caiodalnegro.pousada.entity.Perfil;
import com.caiodalnegro.pousada.entity.SituacaoAcomodacao;
import com.caiodalnegro.pousada.repository.AcomodacaoRepository;
import com.caiodalnegro.pousada.repository.FuncionarioRepository;
import com.caiodalnegro.pousada.security.TokenService;

@ActiveProfiles("test")
@Import(TestcontainersConfiguration.class)
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class AcomodacaoControllerTests {

	private static final String ROTA = "/api/acomodacoes";
	private static final String ROTA_PAINEL = "/api/painel/acomodacoes";
	private static final long ID_INEXISTENTE = 999_999_999L;

	@Autowired
	private MockMvc mvc;

	@Autowired
	private AcomodacaoRepository repository;

	@Autowired
	private FuncionarioRepository funcionarioRepository;

	@Autowired
	private TokenService tokenService;

	@Autowired
	private JdbcTemplate jdbc;

	private String admin;
	private String recepcionista;
	private Long chaleId;
	private Long inativaId;

	@BeforeEach
	void prepararDados() {
		admin = tokenDe("admin@teste.com", Perfil.ADMIN);
		recepcionista = tokenDe("recepcao@teste.com", Perfil.RECEPCIONISTA);
		chaleId = salvar("Chalé", SituacaoAcomodacao.ATIVA);
		salvar("Quarto", SituacaoAcomodacao.MANUTENCAO);
		inativaId = salvar("Antiga", SituacaoAcomodacao.INATIVA);
	}

	@Test
	@DisplayName("O público vê somente as acomodações ativas")
	void listaPublica() throws Exception {
		mvc.perform(get(ROTA))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[*].nome").value(contains("Chalé")));
		mvc.perform(get(ROTA + "/" + chaleId))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.valorDiaria").value(490.0));
		mvc.perform(get(ROTA + "/" + inativaId)).andExpect(status().isNotFound());
	}

	@Test
	@DisplayName("A equipe vê todas as acomodações, e o público não acessa essa lista")
	void listaDoPainel() throws Exception {
		mvc.perform(comToken(get(ROTA_PAINEL), recepcionista))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[*].nome").value(contains("Antiga", "Chalé", "Quarto")));
		mvc.perform(get(ROTA_PAINEL)).andExpect(status().isUnauthorized());
	}

	@Test
	@DisplayName("O administrador cadastra uma acomodação")
	void criar() throws Exception {
		String local = enviar(post(ROTA), admin, json("Cabana", "350.50", "ATIVA"))
				.andExpect(status().isCreated())
				.andExpect(header().exists("Location"))
				.andExpect(jsonPath("$.nome").value("Cabana"))
				.andReturn().getResponse().getHeader("Location");

		mvc.perform(get(local))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.valorDiaria").value(350.5));
	}

	@Test
	@DisplayName("O administrador edita uma acomodação mantendo o nome")
	void atualizar() throws Exception {
		enviar(put(ROTA + "/" + chaleId), admin, json("Chalé", "600.00", "MANUTENCAO"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.situacao").value("MANUTENCAO"));

		repository.flush();
		assertThat(jdbc.queryForObject("SELECT valor_diaria FROM acomodacao WHERE id = ?", BigDecimal.class, chaleId))
				.isEqualByComparingTo("600.00");
	}

	@Test
	@DisplayName("Excluir apenas desativa, preservando o registro")
	void desativar() throws Exception {
		mvc.perform(comToken(delete(ROTA + "/" + chaleId), admin)).andExpect(status().isNoContent());

		repository.flush();
		assertThat(jdbc.queryForObject("SELECT situacao FROM acomodacao WHERE id = ?", String.class, chaleId))
				.isEqualTo("INATIVA");
	}

	@Test
	@DisplayName("Nome repetido devolve 409 no cadastro e na edição")
	void nomeRepetido() throws Exception {
		enviar(post(ROTA), admin, json(" Chalé ", "350.00", "ATIVA")).andExpect(status().isConflict());
		enviar(put(ROTA + "/" + inativaId), admin, json("Chalé", "350.00", "ATIVA"))
				.andExpect(status().isConflict())
				.andExpect(jsonPath("$.detail").value("Já existe uma acomodação com este nome."));
	}

	@Test
	@DisplayName("Dados inválidos devolvem 400 com o erro de cada campo")
	void dadosInvalidos() throws Exception {
		enviar(post(ROTA), admin, """
				{"nome": "", "valorDiaria": 0, "capacidade": 0, "fotoUrl": "javascript:alert(1)"}""")
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.erros.nome").value("Informe o nome"))
				.andExpect(jsonPath("$.erros.valorDiaria").exists())
				.andExpect(jsonPath("$.erros.capacidade").exists())
				.andExpect(jsonPath("$.erros.fotoUrl").exists())
				.andExpect(jsonPath("$.erros.situacao").exists());
	}

	@Test
	@DisplayName("Id inexistente devolve 404")
	void idInexistente() throws Exception {
		String rota = ROTA + "/" + ID_INEXISTENTE;
		mvc.perform(get(rota))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.detail").value("Acomodação não encontrada."));
		enviar(put(rota), admin, json("Cabana", "350.00", "ATIVA")).andExpect(status().isNotFound());
		mvc.perform(comToken(delete(rota), admin)).andExpect(status().isNotFound());
	}

	@Test
	@DisplayName("Alterações sem token devolvem 401")
	void alteracaoSemToken() throws Exception {
		String corpo = json("Cabana", "350.00", "ATIVA");
		mvc.perform(post(ROTA).contentType(MediaType.APPLICATION_JSON).content(corpo))
				.andExpect(status().isUnauthorized());
		mvc.perform(put(ROTA + "/" + chaleId).contentType(MediaType.APPLICATION_JSON).content(corpo))
				.andExpect(status().isUnauthorized());
		mvc.perform(delete(ROTA + "/" + chaleId)).andExpect(status().isUnauthorized());
	}

	@Test
	@DisplayName("Recepcionista não altera acomodações")
	void alteracaoPorRecepcionista() throws Exception {
		String corpo = json("Cabana", "350.00", "ATIVA");
		enviar(post(ROTA), recepcionista, corpo).andExpect(status().isForbidden());
		enviar(put(ROTA + "/" + chaleId), recepcionista, corpo).andExpect(status().isForbidden());
		mvc.perform(comToken(delete(ROTA + "/" + chaleId), recepcionista)).andExpect(status().isForbidden());
	}

	private String tokenDe(String email, Perfil perfil) {
		return tokenService.gerar(funcionarioRepository.saveAndFlush(
				new Funcionario("Teste", email, "hash", perfil))).token();
	}

	private Long salvar(String nome, SituacaoAcomodacao situacao) {
		return repository.saveAndFlush(new Acomodacao(nome, "Descrição", null, 2, new BigDecimal("490.00"),
				LocalTime.of(14, 0), LocalTime.of(10, 0), situacao)).getId();
	}

	private String json(String nome, String valor, String situacao) {
		return """
				{"nome": "%s", "descricao": "Descrição", "fotoUrl": "https://exemplo.com/foto.jpg",
				 "capacidade": 4, "valorDiaria": %s, "horarioCheckin": "14:00", "horarioCheckout": "10:00",
				 "situacao": "%s"}""".formatted(nome, valor, situacao);
	}

	private ResultActions enviar(MockHttpServletRequestBuilder requisicao, String token, String corpo)
			throws Exception {
		return mvc.perform(comToken(requisicao, token).contentType(MediaType.APPLICATION_JSON).content(corpo));
	}

	private MockHttpServletRequestBuilder comToken(MockHttpServletRequestBuilder requisicao, String token) {
		return requisicao.header("Authorization", "Bearer " + token);
	}

}

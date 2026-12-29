package com.caiodalnegro.pousada.controller;

import static org.hamcrest.Matchers.startsWith;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Base64;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

import com.caiodalnegro.pousada.TestcontainersConfiguration;
import com.caiodalnegro.pousada.entity.Funcionario;
import com.caiodalnegro.pousada.entity.Perfil;
import com.caiodalnegro.pousada.repository.FuncionarioRepository;
import com.caiodalnegro.pousada.security.TokenService;
import com.jayway.jsonpath.JsonPath;

@ActiveProfiles("test")
@Import(TestcontainersConfiguration.class)
@SpringBootTest
@AutoConfigureMockMvc // Simula requisições HTTP passando por todos os filtros de segurança.
@Transactional
class AuthControllerTests {

	private static final String EMAIL = "ana@teste.com";
	private static final String SENHA = "Senha-de-teste-1";
	private static final String CREDENCIAIS_INVALIDAS = "E-mail ou senha inválidos.";

	@Autowired
	private MockMvc mvc;

	@Autowired
	private FuncionarioRepository repository;

	@Autowired
	private PasswordEncoder passwordEncoder;

	@Autowired
	private JwtEncoder jwtEncoder;

	private Funcionario ana;

	@BeforeEach
	void cadastrarFuncionario() {
		ana = repository.saveAndFlush(
				new Funcionario("Ana", EMAIL, passwordEncoder.encode(SENHA), Perfil.RECEPCIONISTA));
	}

	@Test
	@DisplayName("O token do login dá acesso aos dados do funcionário")
	void loginCorreto() throws Exception {
		consultarMe(obterToken())
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.email").value(EMAIL))
				.andExpect(jsonPath("$.perfil").value("RECEPCIONISTA"))
				.andExpect(jsonPath("$.senhaHash").doesNotExist());
	}

	@Test
	@DisplayName("Senha errada devolve 401")
	void senhaErrada() throws Exception {
		login(EMAIL, "outra-senha")
				.andExpect(status().isUnauthorized())
				.andExpect(jsonPath("$.detail").value(CREDENCIAIS_INVALIDAS));
	}

	@Test
	@DisplayName("E-mail inexistente devolve a mesma resposta da senha errada")
	void emailInexistente() throws Exception {
		login("ninguem@teste.com", SENHA)
				.andExpect(status().isUnauthorized())
				.andExpect(jsonPath("$.detail").value(CREDENCIAIS_INVALIDAS));
	}

	@Test
	@DisplayName("Conta desativada devolve a mesma resposta da senha errada")
	void contaDesativada() throws Exception {
		ana.desativar();
		repository.saveAndFlush(ana);

		login(EMAIL, SENHA)
				.andExpect(status().isUnauthorized())
				.andExpect(jsonPath("$.detail").value(CREDENCIAIS_INVALIDAS));
	}

	@Test
	@DisplayName("Dados inválidos devolvem 400 com o erro de cada campo")
	void dadosInvalidos() throws Exception {
		login("email-malformado", "")
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.erros.email").value("E-mail inválido"))
				.andExpect(jsonPath("$.erros.senha").value("Informe a senha"));
	}

	@Test
	@DisplayName("Rota protegida sem token devolve 401")
	void semToken() throws Exception {
		mvc.perform(get("/api/auth/me"))
				.andExpect(status().isUnauthorized())
				.andExpect(jsonPath("$.detail").value(startsWith("Autenticação necessária")));
	}

	@Test
	@DisplayName("Alterar o perfil dentro do token invalida a assinatura")
	void tokenAdulterado() throws Exception {
		String[] partes = obterToken().split("\\.");
		String conteudo = new String(Base64.getUrlDecoder().decode(partes[1]), StandardCharsets.UTF_8)
				.replace("RECEPCIONISTA", "ADMIN");
		partes[1] = Base64.getUrlEncoder().withoutPadding()
				.encodeToString(conteudo.getBytes(StandardCharsets.UTF_8));

		consultarMe(String.join(".", partes)).andExpect(status().isUnauthorized());
	}

	@Test
	@DisplayName("Token expirado devolve 401")
	void tokenExpirado() throws Exception {
		Instant agora = Instant.now();
		JwtClaimsSet claims = JwtClaimsSet.builder()
				.issuer(TokenService.EMISSOR)
				.subject(ana.getId().toString())
				.claim(TokenService.CLAIM_PERFIL, "RECEPCIONISTA")
				.issuedAt(agora.minusSeconds(1200))
				.expiresAt(agora.minusSeconds(300))
				.build();
		JwsHeader cabecalho = JwsHeader.with(MacAlgorithm.HS256).build();
		String expirado = jwtEncoder.encode(JwtEncoderParameters.from(cabecalho, claims)).getTokenValue();

		consultarMe(expirado).andExpect(status().isUnauthorized());
	}

	@Test
	@DisplayName("A verificação de saúde continua pública")
	void healthPublico() throws Exception {
		mvc.perform(get("/actuator/health")).andExpect(status().isOk());
	}

	private ResultActions login(String email, String senha) throws Exception {
		return mvc.perform(post("/api/auth/login")
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{"email": "%s", "senha": "%s"}""".formatted(email, senha)));
	}

	private String obterToken() throws Exception {
		String resposta = login(EMAIL, SENHA)
				.andExpect(status().isOk())
				.andReturn().getResponse().getContentAsString();
		return JsonPath.read(resposta, "$.token");
	}

	private ResultActions consultarMe(String token) throws Exception {
		return mvc.perform(get("/api/auth/me").header("Authorization", "Bearer " + token));
	}

}

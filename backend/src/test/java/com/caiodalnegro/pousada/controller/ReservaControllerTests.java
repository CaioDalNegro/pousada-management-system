package com.caiodalnegro.pousada.controller;

import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.empty;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalTime;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.transaction.annotation.Transactional;

import com.caiodalnegro.pousada.TestcontainersConfiguration;
import com.caiodalnegro.pousada.entity.Acomodacao;
import com.caiodalnegro.pousada.entity.Funcionario;
import com.caiodalnegro.pousada.entity.Hospede;
import com.caiodalnegro.pousada.entity.Perfil;
import com.caiodalnegro.pousada.entity.Reserva;
import com.caiodalnegro.pousada.entity.SituacaoAcomodacao;
import com.caiodalnegro.pousada.repository.AcomodacaoRepository;
import com.caiodalnegro.pousada.repository.FuncionarioRepository;
import com.caiodalnegro.pousada.repository.HospedeRepository;
import com.caiodalnegro.pousada.repository.ReservaRepository;
import com.caiodalnegro.pousada.security.TokenService;

@ActiveProfiles("test")
@Import(TestcontainersConfiguration.class)
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class ReservaControllerTests {

	private static final String ROTA = "/api/reservas";
	private static final String ROTA_DISPONIVEIS = "/api/acomodacoes/disponiveis";

	@Autowired
	private MockMvc mvc;

	@Autowired
	private ReservaRepository repository;

	@Autowired
	private AcomodacaoRepository acomodacaoRepository;

	@Autowired
	private HospedeRepository hospedeRepository;

	@Autowired
	private FuncionarioRepository funcionarioRepository;

	@Autowired
	private TokenService tokenService;

	@Autowired
	private Clock relogio;

	private LocalDate hoje;
	private Funcionario ana;
	private Hospede bruno;
	private Acomodacao chale;
	private String recepcionista;
	private String admin;

	@BeforeEach
	void prepararDados() {
		hoje = LocalDate.now(relogio);
		ana = funcionarioRepository.saveAndFlush(
				new Funcionario("Ana", "ana@teste.com", "hash", Perfil.RECEPCIONISTA));
		recepcionista = tokenService.gerar(ana).token();
		admin = tokenService.gerar(funcionarioRepository.saveAndFlush(
				new Funcionario("Admin", "admin@teste.com", "hash", Perfil.ADMIN))).token();
		bruno = hospedeRepository.saveAndFlush(new Hospede("Bruno", "11122233344", "48900000000", null));
		chale = salvarAcomodacao("Chalé", SituacaoAcomodacao.ATIVA);
	}

	@Test
	@DisplayName("Cria a reserva com total calculado e responsável vindo do token")
	void criar() throws Exception {
		String local = reservar(chale, hoje, hoje.plusDays(3), 2)
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.status").value("CONFIRMADA"))
				.andExpect(jsonPath("$.criadoPor.nome").value("Ana"))
				.andExpect(jsonPath("$.noites").value(3))
				.andExpect(jsonPath("$.valorTotal").value(1470.0))
				.andReturn().getResponse().getHeader("Location");

		enviar(get(local)).andExpect(status().isOk()).andExpect(jsonPath("$.hospede.nome").value("Bruno"));
	}

	@Test
	@DisplayName("Reajustar a acomodação não altera reservas existentes")
	void precoCongelado() throws Exception {
		Long id = salvar(chale, hoje, hoje.plusDays(2)).getId();
		chale.atualizar("Chalé", "Descrição", null, 2, new BigDecimal("900.00"), LocalTime.of(14, 0),
				LocalTime.of(10, 0), SituacaoAcomodacao.ATIVA);
		acomodacaoRepository.flush();

		enviar(get(ROTA + "/" + id)).andExpect(jsonPath("$.valorTotal").value(980.0));
	}

	@Test
	@DisplayName("Recusa períodos inválidos e quantidade acima da capacidade")
	void dadosInvalidos() throws Exception {
		reservar(chale, hoje.minusDays(1), hoje.plusDays(1), 2).andExpect(status().isBadRequest());
		reservar(chale, hoje, hoje, 2).andExpect(status().isBadRequest());
		reservar(chale, hoje, hoje.plusDays(1), 3)
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.detail").value("A acomodação comporta no máximo 2 hóspede(s)."));
		enviar(post(ROTA), "{}")
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.erros.dataEntrada").value("Informe a data de entrada"));
	}

	@Test
	@DisplayName("Datas sobrepostas devolvem 409, mas a troca no mesmo dia é aceita")
	void datasOcupadas() throws Exception {
		salvar(chale, hoje.plusDays(5), hoje.plusDays(10));

		reservar(chale, hoje.plusDays(9), hoje.plusDays(12), 2)
				.andExpect(status().isConflict())
				.andExpect(jsonPath("$.detail").value("A acomodação já está reservada neste período."));
		reservar(chale, hoje.plusDays(10), hoje.plusDays(12), 2).andExpect(status().isCreated());
	}

	@Test
	@DisplayName("Não reserva acomodação em manutenção")
	void acomodacaoEmManutencao() throws Exception {
		reservar(salvarAcomodacao("Quarto", SituacaoAcomodacao.MANUTENCAO), hoje, hoje.plusDays(1), 1)
				.andExpect(status().isConflict());
	}

	@Test
	@DisplayName("Check-in e check-out seguem a ordem, e o antecipado libera as datas")
	void hospedagemCompleta() throws Exception {
		String rota = ROTA + "/" + salvar(chale, hoje, hoje.plusDays(5)).getId();

		enviar(post(rota + "/checkout")).andExpect(status().isConflict());
		enviar(post(rota + "/checkin"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.status").value("HOSPEDADA"))
				.andExpect(jsonPath("$.checkinEm").isNotEmpty());
		enviar(post(rota + "/checkin")).andExpect(status().isConflict());
		cancelar(rota, "Desistiu").andExpect(status().isConflict());
		enviar(post(rota + "/checkout"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.status").value("FINALIZADA"))
				.andExpect(jsonPath("$.checkoutEm").isNotEmpty());

		reservar(chale, hoje, hoje.plusDays(5), 2).andExpect(status().isCreated());
	}

	@Test
	@DisplayName("Check-in só vale do dia da entrada até a véspera da saída")
	void checkinForaDoPeriodo() throws Exception {
		Long futura = salvar(chale, hoje.plusDays(1), hoje.plusDays(3)).getId();
		Long vencida = salvar(chale, hoje.minusDays(2), hoje).getId();
		Long atrasada = salvar(salvarAcomodacao("Cabana", SituacaoAcomodacao.ATIVA), hoje.minusDays(1),
				hoje.plusDays(1)).getId();

		enviar(post(ROTA + "/" + futura + "/checkin")).andExpect(status().isConflict());
		enviar(post(ROTA + "/" + vencida + "/checkin")).andExpect(status().isConflict());
		enviar(post(ROTA + "/" + atrasada + "/checkin")).andExpect(status().isOk());
	}

	@Test
	@DisplayName("Check-in espera o check-out do hóspede anterior")
	void checkinComAcomodacaoOcupada() throws Exception {
		Reserva anterior = salvar(chale, hoje.minusDays(2), hoje);
		anterior.registrarCheckin(relogio.instant());
		repository.flush();
		String rota = ROTA + "/" + salvar(chale, hoje, hoje.plusDays(2)).getId() + "/checkin";

		enviar(post(rota))
				.andExpect(status().isConflict())
				.andExpect(jsonPath("$.detail").value("O hóspede anterior ainda não fez o check-out."));
		enviar(post(ROTA + "/" + anterior.getId() + "/checkout")).andExpect(status().isOk());
		enviar(post(rota)).andExpect(status().isOk());
	}

	@Test
	@DisplayName("Cancelar exige motivo e libera as datas")
	void cancelamento() throws Exception {
		String rota = ROTA + "/" + salvar(chale, hoje, hoje.plusDays(2)).getId();

		cancelar(rota, " ").andExpect(status().isBadRequest()).andExpect(jsonPath("$.erros.motivo").exists());
		cancelar(rota, "Desistiu")
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.status").value("CANCELADA"))
				.andExpect(jsonPath("$.motivoCancelamento").value("Desistiu"));
		cancelar(rota, "De novo").andExpect(status().isConflict());
		reservar(chale, hoje, hoje.plusDays(2), 2).andExpect(status().isCreated());
	}

	@Test
	@DisplayName("Filtra a lista por status e período")
	void listar() throws Exception {
		salvar(chale, hoje.plusDays(10), hoje.plusDays(12));
		Reserva cancelada = salvar(chale, hoje, hoje.plusDays(2));
		cancelada.cancelar("Desistiu", relogio.instant());
		repository.flush();

		enviar(get(ROTA)).andExpect(jsonPath("$.totalItens").value(2));
		enviar(get(ROTA).param("status", "CANCELADA"))
				.andExpect(jsonPath("$.itens[*].id").value(contains(cancelada.getId().intValue())));
		// O dia da saída também conta.
		enviar(get(ROTA).param("de", hoje.plusDays(12).toString())).andExpect(jsonPath("$.totalItens").value(1));
		enviar(get(ROTA).param("de", hoje.plusDays(3).toString()).param("ate", hoje.plusDays(9).toString()))
				.andExpect(jsonPath("$.itens").value(empty()));
		enviar(get(ROTA).param("de", hoje.plusDays(1).toString()).param("ate", hoje.toString()))
				.andExpect(status().isBadRequest());
		enviar(get(ROTA).param("status", "OUTRO")).andExpect(status().isBadRequest());
	}

	@Test
	@DisplayName("O público consulta as acomodações livres no período")
	void disponiveis() throws Exception {
		salvarAcomodacao("Cabana", SituacaoAcomodacao.ATIVA);
		salvarAcomodacao("Quarto", SituacaoAcomodacao.MANUTENCAO);
		salvar(chale, hoje.plusDays(1), hoje.plusDays(3));

		consultarDisponiveis(hoje.plusDays(2), hoje.plusDays(4), 2)
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[*].nome").value(contains("Cabana")));
		consultarDisponiveis(hoje.plusDays(3), hoje.plusDays(4), 2)
				.andExpect(jsonPath("$[*].nome").value(contains("Cabana", "Chalé")));
		consultarDisponiveis(hoje.plusDays(3), hoje.plusDays(4), 3).andExpect(jsonPath("$").value(empty()));
		consultarDisponiveis(hoje, hoje, 1).andExpect(status().isBadRequest());
		mvc.perform(get(ROTA_DISPONIVEIS)).andExpect(status().isBadRequest());
	}

	@Test
	@DisplayName("Não desativa acomodação com reserva em aberto, nem pela edição")
	void desativarAcomodacaoReservada() throws Exception {
		Reserva reserva = salvar(chale, hoje, hoje.plusDays(2));
		String rota = "/api/acomodacoes/" + chale.getId();
		String inativa = """
				{"nome": "Chalé", "descricao": "Descrição", "capacidade": 2, "valorDiaria": 490,
				 "horarioCheckin": "14:00", "horarioCheckout": "10:00", "situacao": "INATIVA"}""";

		mvc.perform(comToken(delete(rota), admin)).andExpect(status().isConflict());
		mvc.perform(comToken(put(rota), admin).contentType(MediaType.APPLICATION_JSON).content(inativa))
				.andExpect(status().isConflict());

		reserva.cancelar("Desistiu", relogio.instant());
		repository.flush();
		mvc.perform(comToken(delete(rota), admin)).andExpect(status().isNoContent());
	}

	@Test
	@DisplayName("Registros inexistentes devolvem 404")
	void inexistentes() throws Exception {
		enviar(get(ROTA + "/999999999")).andExpect(status().isNotFound());
		enviar(post(ROTA + "/999999999/checkin")).andExpect(status().isNotFound());
		enviar(post(ROTA), json(999999999L, bruno.getId(), hoje, hoje.plusDays(1), 1))
				.andExpect(status().isNotFound());
		enviar(post(ROTA), json(chale.getId(), 999999999L, hoje, hoje.plusDays(1), 1))
				.andExpect(status().isNotFound());
	}

	@Test
	@DisplayName("Exige token, e uma conta desativada não cria reservas")
	void acesso() throws Exception {
		String rota = ROTA + "/" + salvar(chale, hoje, hoje.plusDays(1)).getId();
		mvc.perform(get(ROTA)).andExpect(status().isUnauthorized());
		mvc.perform(get(rota)).andExpect(status().isUnauthorized());
		mvc.perform(post(ROTA)).andExpect(status().isUnauthorized());
		for (String acao : new String[] { "/checkin", "/checkout", "/cancelamento" }) {
			mvc.perform(post(rota + acao)).andExpect(status().isUnauthorized());
		}

		ana.desativar();
		funcionarioRepository.flush();
		reservar(chale, hoje.plusDays(5), hoje.plusDays(6), 1).andExpect(status().isUnauthorized());
	}

	private Acomodacao salvarAcomodacao(String nome, SituacaoAcomodacao situacao) {
		return acomodacaoRepository.saveAndFlush(new Acomodacao(nome, "Descrição", null, 2,
				new BigDecimal("490.00"), LocalTime.of(14, 0), LocalTime.of(10, 0), situacao));
	}

	/** Grava direto no banco, o que permite preparar reservas com datas passadas. */
	private Reserva salvar(Acomodacao acomodacao, LocalDate entrada, LocalDate saida) {
		return repository.saveAndFlush(new Reserva(acomodacao, bruno, ana, entrada, saida, 2, null));
	}

	private ResultActions reservar(Acomodacao acomodacao, LocalDate entrada, LocalDate saida, int hospedes)
			throws Exception {
		return enviar(post(ROTA), json(acomodacao.getId(), bruno.getId(), entrada, saida, hospedes));
	}

	private ResultActions cancelar(String rota, String motivo) throws Exception {
		return enviar(post(rota + "/cancelamento"), "{\"motivo\": \"%s\"}".formatted(motivo));
	}

	private ResultActions consultarDisponiveis(LocalDate entrada, LocalDate saida, int hospedes) throws Exception {
		return mvc.perform(get(ROTA_DISPONIVEIS)
				.param("entrada", entrada.toString())
				.param("saida", saida.toString())
				.param("hospedes", String.valueOf(hospedes)));
	}

	private String json(Long acomodacaoId, Long hospedeId, LocalDate entrada, LocalDate saida, int hospedes) {
		return """
				{"acomodacaoId": %d, "hospedeId": %d, "dataEntrada": "%s", "dataSaida": "%s",
				 "quantidadeHospedes": %d}""".formatted(acomodacaoId, hospedeId, entrada, saida, hospedes);
	}

	private ResultActions enviar(MockHttpServletRequestBuilder requisicao) throws Exception {
		return mvc.perform(comToken(requisicao, recepcionista));
	}

	private ResultActions enviar(MockHttpServletRequestBuilder requisicao, String corpo) throws Exception {
		return enviar(requisicao.contentType(MediaType.APPLICATION_JSON).content(corpo));
	}

	private MockHttpServletRequestBuilder comToken(MockHttpServletRequestBuilder requisicao, String token) {
		return requisicao.header("Authorization", "Bearer " + token);
	}

}

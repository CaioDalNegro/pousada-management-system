package com.caiodalnegro.pousada;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDate;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

/**
 * Verifica a restrição do banco que impede reservas sobrepostas.
 * Usa SQL direto para testar o PostgreSQL, sem depender das regras em Java.
 */
@ActiveProfiles("test")
@Import(TestcontainersConfiguration.class)
@SpringBootTest
@Transactional // Desfaz os dados ao final de cada teste.
class ReservaConstraintTests {

	private static final LocalDate DIA_10 = LocalDate.of(2030, 1, 10);
	private static final LocalDate DIA_12 = LocalDate.of(2030, 1, 12);
	private static final LocalDate DIA_15 = LocalDate.of(2030, 1, 15);
	private static final LocalDate DIA_18 = LocalDate.of(2030, 1, 18);

	@Autowired
	private JdbcTemplate jdbc;

	private Long funcionarioId;
	private Long hospedeId;
	private Long chaleId;

	@BeforeEach
	void prepararDados() {
		funcionarioId = inserir("""
				INSERT INTO funcionario (nome, email, senha_hash, perfil)
				VALUES ('Ana', 'ana@teste.com', 'hash', 'RECEPCIONISTA') RETURNING id""");
		hospedeId = inserir("""
				INSERT INTO hospede (nome, documento, telefone)
				VALUES ('Bruno', '00000000000', '48900000000') RETURNING id""");
		chaleId = inserirAcomodacao("Chalé");
	}

	@Test
	@DisplayName("Recusa reservas com datas sobrepostas na mesma acomodação")
	void recusaSobreposicao() {
		reservar(chaleId, DIA_10, DIA_15);

		assertThatThrownBy(() -> reservar(chaleId, DIA_12, DIA_18))
				.isInstanceOf(DataIntegrityViolationException.class)
				.hasMessageContaining("ex_reserva_sem_sobreposicao");
	}

	@Test
	@DisplayName("Aceita uma entrada no mesmo dia da saída anterior")
	void aceitaTrocaNoMesmoDia() {
		reservar(chaleId, DIA_10, DIA_15);

		assertThatCode(() -> reservar(chaleId, DIA_15, DIA_18)).doesNotThrowAnyException();
	}

	@Test
	@DisplayName("Libera as datas quando a reserva é cancelada")
	void cancelamentoLiberaDatas() {
		Long reservaId = reservar(chaleId, DIA_10, DIA_15);
		jdbc.update("UPDATE reserva SET status = 'CANCELADA', cancelada_em = now() WHERE id = ?", reservaId);

		assertThatCode(() -> reservar(chaleId, DIA_10, DIA_15)).doesNotThrowAnyException();
	}

	@Test
	@DisplayName("Aceita as mesmas datas em acomodações diferentes")
	void aceitaAcomodacoesDiferentes() {
		reservar(chaleId, DIA_10, DIA_15);
		Long cabanaId = inserirAcomodacao("Cabana");

		assertThatCode(() -> reservar(cabanaId, DIA_10, DIA_15)).doesNotThrowAnyException();
	}

	private Long inserirAcomodacao(String nome) {
		return inserir("""
				INSERT INTO acomodacao (nome, descricao, capacidade, valor_diaria)
				VALUES (?, 'Descrição', 2, 490.00) RETURNING id""", nome);
	}

	private Long reservar(Long acomodacaoId, LocalDate entrada, LocalDate saida) {
		return inserir("""
				INSERT INTO reserva (acomodacao_id, hospede_id, criado_por_id,
				                     data_entrada, data_saida, quantidade_hospedes, valor_diaria)
				VALUES (?, ?, ?, ?, ?, 2, 490.00) RETURNING id""",
				acomodacaoId, hospedeId, funcionarioId, entrada, saida);
	}

	private Long inserir(String sql, Object... parametros) {
		return jdbc.queryForObject(sql, Long.class, parametros);
	}

}

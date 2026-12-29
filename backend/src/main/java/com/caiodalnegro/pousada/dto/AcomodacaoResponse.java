package com.caiodalnegro.pousada.dto;

import java.math.BigDecimal;
import java.time.LocalTime;

import com.caiodalnegro.pousada.entity.Acomodacao;
import com.caiodalnegro.pousada.entity.SituacaoAcomodacao;

/** Dados da acomodação devolvidos pela API. */
public record AcomodacaoResponse(Long id, String nome, String descricao, String fotoUrl, int capacidade,
		BigDecimal valorDiaria, LocalTime horarioCheckin, LocalTime horarioCheckout, SituacaoAcomodacao situacao) {

	public static AcomodacaoResponse de(Acomodacao acomodacao) {
		return new AcomodacaoResponse(acomodacao.getId(), acomodacao.getNome(), acomodacao.getDescricao(),
				acomodacao.getFotoUrl(), acomodacao.getCapacidade(), acomodacao.getValorDiaria(),
				acomodacao.getHorarioCheckin(), acomodacao.getHorarioCheckout(), acomodacao.getSituacao());
	}

}

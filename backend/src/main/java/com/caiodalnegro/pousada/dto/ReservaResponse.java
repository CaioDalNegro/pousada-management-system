package com.caiodalnegro.pousada.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

import com.caiodalnegro.pousada.entity.Reserva;
import com.caiodalnegro.pousada.entity.StatusReserva;

/** Dados da reserva devolvidos pela API, visíveis apenas para a equipe. */
public record ReservaResponse(Long id, Resumo acomodacao, Resumo hospede, Resumo criadoPor, LocalDate dataEntrada,
		LocalDate dataSaida, int quantidadeHospedes, long noites, BigDecimal valorDiaria, BigDecimal valorTotal,
		StatusReserva status, Instant checkinEm, Instant checkoutEm, Instant canceladaEm,
		String motivoCancelamento, String observacoes) {

	/** O suficiente para identificar um registro relacionado. */
	public record Resumo(Long id, String nome) {
	}

	public static ReservaResponse de(Reserva reserva) {
		return new ReservaResponse(reserva.getId(),
				new Resumo(reserva.getAcomodacao().getId(), reserva.getAcomodacao().getNome()),
				new Resumo(reserva.getHospede().getId(), reserva.getHospede().getNome()),
				new Resumo(reserva.getCriadoPor().getId(), reserva.getCriadoPor().getNome()),
				reserva.getDataEntrada(), reserva.getDataSaida(), reserva.getQuantidadeHospedes(),
				reserva.getNoites(), reserva.getValorDiaria(), reserva.getValorTotal(), reserva.getStatus(),
				reserva.getCheckinEm(), reserva.getCheckoutEm(), reserva.getCanceladaEm(),
				reserva.getMotivoCancelamento(), reserva.getObservacoes());
	}

}

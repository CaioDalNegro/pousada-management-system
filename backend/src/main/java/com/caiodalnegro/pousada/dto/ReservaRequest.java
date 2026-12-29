package com.caiodalnegro.pousada.dto;

import java.time.LocalDate;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

/** Dados enviados para criar uma reserva. O preço e o responsável são definidos pela API. */
public record ReservaRequest(
		@NotNull(message = "Informe a acomodação")
		Long acomodacaoId,

		@NotNull(message = "Informe o hóspede")
		Long hospedeId,

		@NotNull(message = "Informe a data de entrada")
		LocalDate dataEntrada,

		@NotNull(message = "Informe a data de saída")
		LocalDate dataSaida,

		@NotNull(message = "Informe a quantidade de hóspedes")
		@Positive(message = "A quantidade de hóspedes deve ser maior que zero")
		Integer quantidadeHospedes,

		@Size(max = 1000, message = "As observações devem ter no máximo 1000 caracteres")
		String observacoes) {
}

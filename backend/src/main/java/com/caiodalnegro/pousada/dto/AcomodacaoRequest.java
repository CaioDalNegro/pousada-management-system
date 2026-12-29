package com.caiodalnegro.pousada.dto;

import java.math.BigDecimal;
import java.time.LocalTime;

import com.caiodalnegro.pousada.entity.SituacaoAcomodacao;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

/** Dados enviados para cadastrar ou editar uma acomodação. Somente a foto é opcional. */
public record AcomodacaoRequest(
		@NotBlank(message = "Informe o nome")
		@Size(max = 80, message = "O nome deve ter no máximo 80 caracteres")
		String nome,

		@NotBlank(message = "Informe a descrição")
		String descricao,

		@Size(max = 500, message = "O endereço da foto deve ter no máximo 500 caracteres")
		@Pattern(regexp = "https?://\\S+", message = "O endereço da foto deve começar com http:// ou https://")
		String fotoUrl,

		@NotNull(message = "Informe a capacidade")
		@Positive(message = "A capacidade deve ser maior que zero")
		Integer capacidade,

		@NotNull(message = "Informe o valor da diária")
		@Positive(message = "O valor da diária deve ser maior que zero")
		@Digits(integer = 8, fraction = 2, message = "O valor deve ter até 8 dígitos inteiros e 2 decimais")
		BigDecimal valorDiaria,

		@NotNull(message = "Informe o horário de check-in")
		LocalTime horarioCheckin,

		@NotNull(message = "Informe o horário de check-out")
		LocalTime horarioCheckout,

		@NotNull(message = "Informe a situação")
		SituacaoAcomodacao situacao) {
}

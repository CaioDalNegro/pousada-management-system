package com.caiodalnegro.pousada.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** Dados enviados para cadastrar ou editar um hóspede. Somente o e-mail é opcional. */
public record HospedeRequest(
		@NotBlank(message = "Informe o nome")
		@Size(max = 120, message = "O nome deve ter no máximo 120 caracteres")
		String nome,

		// Conta apenas letras e números; a pontuação é aceita e removida antes de gravar.
		@NotNull(message = "Informe o documento")
		@Pattern(regexp = "[.\\-/\\s]*(?:[A-Za-z0-9][.\\-/\\s]*){5,20}",
				message = "O documento deve ter de 5 a 20 letras ou números")
		String documento,

		@NotNull(message = "Informe o telefone")
		@Pattern(regexp = "[0-9+() \\-]{8,20}", message = "Telefone inválido")
		String telefone,

		@Email(message = "E-mail inválido")
		@Size(max = 160, message = "O e-mail deve ter no máximo 160 caracteres")
		String email) {
}

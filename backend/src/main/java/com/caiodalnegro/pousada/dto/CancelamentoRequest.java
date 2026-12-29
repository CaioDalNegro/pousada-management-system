package com.caiodalnegro.pousada.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Justificativa do cancelamento, guardada no histórico da reserva. */
public record CancelamentoRequest(
		@NotBlank(message = "Informe o motivo do cancelamento")
		@Size(max = 255, message = "O motivo deve ter no máximo 255 caracteres")
		String motivo) {
}

package com.caiodalnegro.pousada.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Troca da própria senha. A atual impede a troca por quem encontrar a sessão aberta. */
public record TrocaSenhaRequest(
		@NotBlank(message = "Informe a senha atual")
		String senhaAtual,

		@NotNull(message = "Informe a nova senha")
		@Size(min = 8, max = 72, message = "A senha deve ter de 8 a 72 caracteres")
		String novaSenha) {

	/** Evita que as senhas apareçam nos logs. */
	@Override
	public String toString() {
		return "TrocaSenhaRequest[senhaAtual=***, novaSenha=***]";
	}

}

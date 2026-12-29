package com.caiodalnegro.pousada.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Nova senha definida pelo administrador para outro funcionário. */
public record RedefinicaoSenhaRequest(
		@NotNull(message = "Informe a nova senha")
		@Size(min = 8, max = 72, message = "A senha deve ter de 8 a 72 caracteres")
		String novaSenha) {

	/** Evita que a senha apareça nos logs. */
	@Override
	public String toString() {
		return "RedefinicaoSenhaRequest[novaSenha=***]";
	}

}

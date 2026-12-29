package com.caiodalnegro.pousada.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Credenciais enviadas no login. */
public record LoginRequest(
		@NotBlank(message = "Informe o e-mail")
		@Email(message = "E-mail inválido")
		String email,

		// O BCrypt considera no máximo 72 bytes.
		@NotBlank(message = "Informe a senha")
		@Size(max = 72, message = "A senha deve ter no máximo 72 caracteres")
		String senha) {

	/** Evita que a senha apareça nos logs. */
	@Override
	public String toString() {
		return "LoginRequest[email=" + email + ", senha=***]";
	}

}

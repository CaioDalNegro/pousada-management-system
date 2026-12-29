package com.caiodalnegro.pousada.dto;

import com.caiodalnegro.pousada.entity.Perfil;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Dados enviados para cadastrar um funcionário, com a senha inicial. */
public record FuncionarioCriacaoRequest(
		@NotBlank(message = "Informe o nome")
		@Size(max = 120, message = "O nome deve ter no máximo 120 caracteres")
		String nome,

		@NotBlank(message = "Informe o e-mail")
		@Email(message = "E-mail inválido")
		@Size(max = 160, message = "O e-mail deve ter no máximo 160 caracteres")
		String email,

		@NotNull(message = "Informe a senha")
		@Size(min = 8, max = 72, message = "A senha deve ter de 8 a 72 caracteres")
		String senha,

		@NotNull(message = "Informe o perfil")
		Perfil perfil) {

	/** Evita que a senha apareça nos logs. */
	@Override
	public String toString() {
		return "FuncionarioCriacaoRequest[email=" + email + ", perfil=" + perfil + ", senha=***]";
	}

}

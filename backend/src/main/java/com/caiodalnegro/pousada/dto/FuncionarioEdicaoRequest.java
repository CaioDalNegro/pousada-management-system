package com.caiodalnegro.pousada.dto;

import com.caiodalnegro.pousada.entity.Perfil;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Dados enviados para editar um funcionário. A senha e a situação têm rotas próprias. */
public record FuncionarioEdicaoRequest(
		@NotBlank(message = "Informe o nome")
		@Size(max = 120, message = "O nome deve ter no máximo 120 caracteres")
		String nome,

		@NotBlank(message = "Informe o e-mail")
		@Email(message = "E-mail inválido")
		@Size(max = 160, message = "O e-mail deve ter no máximo 160 caracteres")
		String email,

		@NotNull(message = "Informe o perfil")
		Perfil perfil) {
}

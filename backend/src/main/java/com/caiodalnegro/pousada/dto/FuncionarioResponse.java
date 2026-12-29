package com.caiodalnegro.pousada.dto;

import com.caiodalnegro.pousada.entity.Funcionario;
import com.caiodalnegro.pousada.entity.Perfil;

/** Dados do funcionário que podem sair da API. O hash da senha fica de fora. */
public record FuncionarioResponse(Long id, String nome, String email, Perfil perfil, boolean ativo) {

	public static FuncionarioResponse de(Funcionario funcionario) {
		return new FuncionarioResponse(funcionario.getId(), funcionario.getNome(), funcionario.getEmail(),
				funcionario.getPerfil(), funcionario.isAtivo());
	}

}

package com.caiodalnegro.pousada.dto;

import com.caiodalnegro.pousada.entity.Hospede;

/** Dados do hóspede devolvidos pela API, visíveis apenas para a equipe. */
public record HospedeResponse(Long id, String nome, String documento, String telefone, String email) {

	public static HospedeResponse de(Hospede hospede) {
		return new HospedeResponse(hospede.getId(), hospede.getNome(), hospede.getDocumento(),
				hospede.getTelefone(), hospede.getEmail());
	}

}

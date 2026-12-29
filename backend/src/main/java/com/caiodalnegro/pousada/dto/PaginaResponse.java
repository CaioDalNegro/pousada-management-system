package com.caiodalnegro.pousada.dto;

import java.util.List;

import org.springframework.data.domain.Page;

/** Parte de uma lista longa. A primeira página é a 0. */
public record PaginaResponse<T>(List<T> itens, int pagina, int tamanho, long totalItens, int totalPaginas) {

	public static <T> PaginaResponse<T> de(Page<T> page) {
		return new PaginaResponse<>(page.getContent(), page.getNumber(), page.getSize(), page.getTotalElements(),
				page.getTotalPages());
	}

}

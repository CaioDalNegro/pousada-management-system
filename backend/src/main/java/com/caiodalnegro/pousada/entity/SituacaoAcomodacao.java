package com.caiodalnegro.pousada.entity;

/** Disponibilidade geral da acomodação, independente das reservas. */
public enum SituacaoAcomodacao {
	ATIVA,			// Aparece no site e pode ser reservada.
	MANUTENCAO,		// Temporariamente fora de uso.
	INATIVA			// Retirada de uso, mantida apenas pelo histórico.
}

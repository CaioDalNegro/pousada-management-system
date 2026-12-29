package com.caiodalnegro.pousada.dto;

import java.time.Instant;

/** Token de acesso e o momento em que ele deixa de valer. */
public record LoginResponse(String token, Instant expiraEm) {

	/** Quem possui o token acessa o sistema, então ele também não deve ir para os logs. */
	@Override
	public String toString() {
		return "LoginResponse[token=***, expiraEm=" + expiraEm + "]";
	}

}

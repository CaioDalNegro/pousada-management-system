package com.caiodalnegro.pousada.exception;

import java.time.Duration;

/** Houve tentativas demais. O cliente recebe o status 429 e o tempo de espera. */
public class LimiteExcedidoException extends RuntimeException {

	private final Duration espera;

	public LimiteExcedidoException(Duration espera) {
		super("Limite de tentativas excedido");
		this.espera = espera;
	}

	public Duration getEspera() {
		return espera;
	}

}

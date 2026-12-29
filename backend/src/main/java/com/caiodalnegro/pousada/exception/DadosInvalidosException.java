package com.caiodalnegro.pousada.exception;

/** Os dados enviados violam uma regra. A mensagem é exibida ao cliente, com status 400. */
public class DadosInvalidosException extends RuntimeException {

	public DadosInvalidosException(String mensagem) {
		super(mensagem);
	}

}

package com.caiodalnegro.pousada.exception;

/** A operação conflita com dados já cadastrados. A mensagem é exibida ao cliente, com status 409. */
public class ConflitoException extends RuntimeException {

	public ConflitoException(String mensagem) {
		super(mensagem);
	}

}

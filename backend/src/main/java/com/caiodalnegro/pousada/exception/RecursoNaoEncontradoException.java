package com.caiodalnegro.pousada.exception;

/** O registro pedido não existe. A mensagem é exibida ao cliente, com status 404. */
public class RecursoNaoEncontradoException extends RuntimeException {

	public RecursoNaoEncontradoException(String mensagem) {
		super(mensagem);
	}

}

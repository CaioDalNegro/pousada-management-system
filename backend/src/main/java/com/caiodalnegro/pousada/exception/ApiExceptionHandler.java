package com.caiodalnegro.pousada.exception;

import java.util.LinkedHashMap;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.InternalAuthenticationServiceException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

/**
 * Converte exceções em respostas no formato {@link ProblemDetail}, igual para toda a API.
 *
 * <p>A classe pai já trata os erros comuns do Spring MVC, como JSON malformado.
 */
@RestControllerAdvice
public class ApiExceptionHandler extends ResponseEntityExceptionHandler {

	private static final Logger log = LoggerFactory.getLogger(ApiExceptionHandler.class);

	/** A mensagem é a mesma nos dois casos para não revelar quais e-mails estão cadastrados. */
	@ExceptionHandler({ BadCredentialsException.class, DisabledException.class })
	ResponseEntity<ProblemDetail> tratarCredenciaisInvalidas(AuthenticationException ex) {
		return naoAutenticado("E-mail ou senha inválidos.");
	}

	/** Token ausente, inválido ou expirado. */
	@ExceptionHandler(AuthenticationException.class)
	ResponseEntity<ProblemDetail> tratarNaoAutenticado(AuthenticationException ex) {
		return naoAutenticado("Autenticação necessária. Faça login novamente.");
	}

	@ExceptionHandler(AccessDeniedException.class)
	ResponseEntity<ProblemDetail> tratarAcessoNegado(AccessDeniedException ex) {
		return responder(HttpStatus.FORBIDDEN, "Você não tem permissão para esta ação.");
	}

	@ExceptionHandler(RecursoNaoEncontradoException.class)
	ResponseEntity<ProblemDetail> tratarNaoEncontrado(RecursoNaoEncontradoException ex) {
		return responder(HttpStatus.NOT_FOUND, ex.getMessage());
	}

	@ExceptionHandler(DadosInvalidosException.class)
	ResponseEntity<ProblemDetail> tratarDadosInvalidos(DadosInvalidosException ex) {
		return responder(HttpStatus.BAD_REQUEST, ex.getMessage());
	}

	@ExceptionHandler(ConflitoException.class)
	ResponseEntity<ProblemDetail> tratarConflito(ConflitoException ex) {
		return responder(HttpStatus.CONFLICT, ex.getMessage());
	}

	@ExceptionHandler(LimiteExcedidoException.class)
	ResponseEntity<ProblemDetail> tratarLimiteExcedido(LimiteExcedidoException ex) {
		// Arredonda para cima: ao fim do tempo informado, a espera já terminou.
		long segundos = ex.getEspera().plusMillis(999).toSeconds();
		long minutos = (segundos + 59) / 60;
		String detalhe = "Muitas tentativas de login. Tente novamente em %d %s."
				.formatted(minutos, minutos == 1 ? "minuto" : "minutos");
		return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
				.header(HttpHeaders.RETRY_AFTER, String.valueOf(segundos))
				.body(ProblemDetail.forStatusAndDetail(HttpStatus.TOO_MANY_REQUESTS, detalhe));
	}

	/**
	 * Falhas inesperadas: o detalhe técnico vai para o log, nunca para o cliente.
	 * Inclui falhas internas durante o login, como o banco fora do ar.
	 */
	@ExceptionHandler({ Exception.class, InternalAuthenticationServiceException.class })
	ResponseEntity<ProblemDetail> tratarErroInesperado(Exception ex) {
		log.error("Erro inesperado", ex);
		return responder(HttpStatus.INTERNAL_SERVER_ERROR, "Erro interno. Tente novamente mais tarde.");
	}

	/** Acrescenta à resposta 400 a mensagem de cada campo inválido. */
	@Override
	protected ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException ex,
			HttpHeaders headers, HttpStatusCode status, WebRequest request) {
		Map<String, String> erros = new LinkedHashMap<>();
		// Mantém apenas a primeira mensagem quando um campo tem mais de um erro.
		ex.getBindingResult().getFieldErrors()
				.forEach(erro -> erros.putIfAbsent(erro.getField(), erro.getDefaultMessage()));

		ProblemDetail problema = ProblemDetail.forStatusAndDetail(status, "Há campos inválidos.");
		problema.setProperty("erros", erros);
		return handleExceptionInternal(ex, problema, headers, status, request);
	}

	private ResponseEntity<ProblemDetail> naoAutenticado(String detalhe) {
		return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
				// Informa ao cliente o tipo de autenticação esperado.
				.header(HttpHeaders.WWW_AUTHENTICATE, "Bearer")
				.body(ProblemDetail.forStatusAndDetail(HttpStatus.UNAUTHORIZED, detalhe));
	}

	private ResponseEntity<ProblemDetail> responder(HttpStatus status, String detalhe) {
		return ResponseEntity.status(status).body(ProblemDetail.forStatusAndDetail(status, detalhe));
	}

}

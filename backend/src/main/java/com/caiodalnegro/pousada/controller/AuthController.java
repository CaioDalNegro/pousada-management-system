package com.caiodalnegro.pousada.controller;

import java.time.Duration;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.caiodalnegro.pousada.config.SessaoProperties;
import com.caiodalnegro.pousada.dto.FuncionarioResponse;
import com.caiodalnegro.pousada.dto.LoginRequest;
import com.caiodalnegro.pousada.dto.LoginResponse;
import com.caiodalnegro.pousada.dto.TrocaSenhaRequest;
import com.caiodalnegro.pousada.service.AuthService;
import com.caiodalnegro.pousada.service.FuncionarioService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;

/** Recebe as requisições de autenticação e delega as regras ao {@link AuthService}. */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

	private static final String COOKIE_SESSAO = "sessao";

	private final AuthService authService;
	private final FuncionarioService funcionarioService;
	private final SessaoProperties sessaoProperties;

	public AuthController(AuthService authService, FuncionarioService funcionarioService,
			SessaoProperties sessaoProperties) {
		this.authService = authService;
		this.funcionarioService = funcionarioService;
		this.sessaoProperties = sessaoProperties;
	}

	// @Valid aplica as validações do DTO antes de o método ser executado.
	@PostMapping("/login")
	public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest request,
			@CookieValue(name = COOKIE_SESSAO, required = false) String sessaoAnterior,
			HttpServletRequest requisicao) {
		AuthService.LoginRealizado login = authService.login(request, sessaoAnterior,
				requisicao.getRemoteAddr());
		return ResponseEntity.ok()
				.header(HttpHeaders.SET_COOKIE, criarCookie(login.tokenSessao(), sessaoProperties.validade()))
				.body(login.resposta());
	}

	/** Troca a sessão, enviada pelo navegador no cookie, por um novo token de acesso. */
	@PostMapping("/renovacao")
	public LoginResponse renovar(@CookieValue(name = COOKIE_SESSAO, required = false) String sessao) {
		return authService.renovar(sessao);
	}

	@PostMapping("/logout")
	public ResponseEntity<Void> logout(@CookieValue(name = COOKIE_SESSAO, required = false) String sessao) {
		authService.logout(sessao);
		// Duração zero faz o navegador apagar o cookie.
		return ResponseEntity.noContent()
				.header(HttpHeaders.SET_COOKIE, criarCookie("", Duration.ZERO))
				.build();
	}

	// O Spring Security já validou o token e o entrega aqui como parâmetro.
	@GetMapping("/me")
	public FuncionarioResponse me(@AuthenticationPrincipal Jwt jwt) {
		return authService.buscarLogado(Long.valueOf(jwt.getSubject()));
	}

	@PutMapping("/senha")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void trocarSenha(@Valid @RequestBody TrocaSenhaRequest request, @AuthenticationPrincipal Jwt jwt,
			@CookieValue(name = COOKIE_SESSAO, required = false) String sessao) {
		funcionarioService.trocarPropriaSenha(Long.valueOf(jwt.getSubject()), request, sessao);
	}

	private String criarCookie(String valor, Duration validade) {
		return ResponseCookie.from(COOKIE_SESSAO, valor)
				// O JavaScript da página não consegue ler o cookie.
				.httpOnly(true)
				.secure(sessaoProperties.cookieSeguro())
				// Não é enviado em requisições iniciadas por outros sites.
				.sameSite("Strict")
				.path("/api/auth")
				.maxAge(validade)
				.build()
				.toString();
	}

}

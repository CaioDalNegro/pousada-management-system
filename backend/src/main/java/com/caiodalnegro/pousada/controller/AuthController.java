package com.caiodalnegro.pousada.controller;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.caiodalnegro.pousada.dto.FuncionarioResponse;
import com.caiodalnegro.pousada.dto.LoginRequest;
import com.caiodalnegro.pousada.dto.LoginResponse;
import com.caiodalnegro.pousada.service.AuthService;

import jakarta.validation.Valid;

/** Recebe as requisições de autenticação e delega as regras ao {@link AuthService}. */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

	private final AuthService authService;

	public AuthController(AuthService authService) {
		this.authService = authService;
	}

	// @Valid aplica as validações do DTO antes de o método ser executado.
	@PostMapping("/login")
	public LoginResponse login(@Valid @RequestBody LoginRequest request) {
		return authService.login(request);
	}

	// O Spring Security já validou o token e o entrega aqui como parâmetro.
	@GetMapping("/me")
	public FuncionarioResponse me(@AuthenticationPrincipal Jwt jwt) {
		return authService.buscarLogado(Long.valueOf(jwt.getSubject()));
	}

}

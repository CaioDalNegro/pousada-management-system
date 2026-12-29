package com.caiodalnegro.pousada.service;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.InsufficientAuthenticationException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

import com.caiodalnegro.pousada.dto.FuncionarioResponse;
import com.caiodalnegro.pousada.dto.LoginRequest;
import com.caiodalnegro.pousada.dto.LoginResponse;
import com.caiodalnegro.pousada.entity.Funcionario;
import com.caiodalnegro.pousada.repository.FuncionarioRepository;
import com.caiodalnegro.pousada.security.TokenService;

/** Coordena o login e a identificação do funcionário logado. */
@Service
public class AuthService {

	private final AuthenticationManager authenticationManager;
	private final FuncionarioRepository funcionarioRepository;
	private final TokenService tokenService;

	public AuthService(AuthenticationManager authenticationManager, FuncionarioRepository funcionarioRepository,
			TokenService tokenService) {
		this.authenticationManager = authenticationManager;
		this.funcionarioRepository = funcionarioRepository;
		this.tokenService = tokenService;
	}

	public LoginResponse login(LoginRequest request) {
		// Lança uma exceção se as credenciais forem inválidas ou a conta estiver desativada.
		Authentication autenticacao = authenticationManager.authenticate(
				UsernamePasswordAuthenticationToken.unauthenticated(request.email(), request.senha()));

		Funcionario funcionario = funcionarioRepository.findByEmail(autenticacao.getName()).orElseThrow();
		return tokenService.gerar(funcionario);
	}

	public FuncionarioResponse buscarLogado(Long funcionarioId) {
		// O token pode ser anterior à desativação da conta, por isso a nova verificação.
		return funcionarioRepository.findById(funcionarioId)
				.filter(Funcionario::isAtivo)
				.map(FuncionarioResponse::de)
				.orElseThrow(() -> new InsufficientAuthenticationException("Conta indisponível"));
	}

}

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
	private final SessaoService sessaoService;

	public AuthService(AuthenticationManager authenticationManager, FuncionarioRepository funcionarioRepository,
			TokenService tokenService, SessaoService sessaoService) {
		this.authenticationManager = authenticationManager;
		this.funcionarioRepository = funcionarioRepository;
		this.tokenService = tokenService;
		this.sessaoService = sessaoService;
	}

	/** Resultado do login: a resposta vai no corpo, e o token da sessão, em um cookie. */
	public record LoginRealizado(LoginResponse resposta, String tokenSessao) {
	}

	/** @param sessaoAnterior sessão que já estava aberta no navegador, ou null */
	public LoginRealizado login(LoginRequest request, String sessaoAnterior) {
		// Lança uma exceção se as credenciais forem inválidas ou a conta estiver desativada.
		Authentication autenticacao = authenticationManager.authenticate(
				UsernamePasswordAuthenticationToken.unauthenticated(request.email(), request.senha()));

		Funcionario funcionario = funcionarioRepository.findByEmail(autenticacao.getName()).orElseThrow();
		sessaoService.encerrar(sessaoAnterior);
		return new LoginRealizado(tokenService.gerar(funcionario), sessaoService.abrir(funcionario));
	}

	public LoginResponse renovar(String tokenSessao) {
		return tokenService.gerar(sessaoService.buscarFuncionario(tokenSessao));
	}

	public void logout(String tokenSessao) {
		sessaoService.encerrar(tokenSessao);
	}

	public FuncionarioResponse buscarLogado(Long funcionarioId) {
		// O token pode ser anterior à desativação da conta, por isso a nova verificação.
		return funcionarioRepository.findById(funcionarioId)
				.filter(Funcionario::isAtivo)
				.map(FuncionarioResponse::de)
				.orElseThrow(() -> new InsufficientAuthenticationException("Conta indisponível"));
	}

}

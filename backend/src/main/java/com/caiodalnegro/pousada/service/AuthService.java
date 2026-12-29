package com.caiodalnegro.pousada.service;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.InsufficientAuthenticationException;
import org.springframework.security.authentication.InternalAuthenticationServiceException;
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
	private final LimiteLoginService limiteLoginService;

	public AuthService(AuthenticationManager authenticationManager, FuncionarioRepository funcionarioRepository,
			TokenService tokenService, SessaoService sessaoService, LimiteLoginService limiteLoginService) {
		this.authenticationManager = authenticationManager;
		this.funcionarioRepository = funcionarioRepository;
		this.tokenService = tokenService;
		this.sessaoService = sessaoService;
		this.limiteLoginService = limiteLoginService;
	}

	/** Resultado do login: a resposta vai no corpo, e o token da sessão, em um cookie. */
	public record LoginRealizado(LoginResponse resposta, String tokenSessao) {
	}

	/**
	 * @param sessaoAnterior sessão que já estava aberta no navegador, ou null
	 * @param ip             endereço de onde veio a tentativa
	 */
	public LoginRealizado login(LoginRequest request, String sessaoAnterior, String ip) {
		limiteLoginService.registrar(request.email(), ip);
		Authentication autenticacao = autenticar(request, ip);
		limiteLoginService.confirmarSucesso(request.email(), ip);

		Funcionario funcionario = funcionarioRepository.findByEmail(autenticacao.getName()).orElseThrow();
		sessaoService.encerrar(sessaoAnterior);
		return new LoginRealizado(tokenService.gerar(funcionario), sessaoService.abrir(funcionario));
	}

	/** Lança uma exceção se as credenciais forem inválidas ou a conta estiver desativada. */
	private Authentication autenticar(LoginRequest request, String ip) {
		try {
			return authenticationManager.authenticate(
					UsernamePasswordAuthenticationToken.unauthenticated(request.email(), request.senha()));
		}
		catch (InternalAuthenticationServiceException ex) {
			// Uma falha do sistema não é erro de quem tentou entrar.
			limiteLoginService.desfazer(request.email(), ip);
			throw ex;
		}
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

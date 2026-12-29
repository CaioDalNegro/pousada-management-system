package com.caiodalnegro.pousada.security;

import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.caiodalnegro.pousada.entity.Funcionario;
import com.caiodalnegro.pousada.repository.FuncionarioRepository;

/**
 * Ensina o Spring Security a buscar funcionários.
 *
 * <p>Ele só conhece o tipo {@link UserDetails}, então esta classe faz a tradução.
 * A comparação da senha é feita pelo próprio Spring Security.
 */
@Service
public class FuncionarioDetailsService implements UserDetailsService {

	private final FuncionarioRepository funcionarioRepository;

	public FuncionarioDetailsService(FuncionarioRepository funcionarioRepository) {
		this.funcionarioRepository = funcionarioRepository;
	}

	@Override
	public UserDetails loadUserByUsername(String email) {
		Funcionario funcionario = funcionarioRepository.findByEmail(Funcionario.normalizarEmail(email))
				.orElseThrow(() -> new UsernameNotFoundException("Funcionário não encontrado"));

		return User.withUsername(funcionario.getEmail())
				.password(funcionario.getSenhaHash())
				.roles(funcionario.getPerfil().name())
				// Uma conta desativada é recusada mesmo com a senha correta.
				.disabled(!funcionario.isAtivo())
				.build();
	}

}

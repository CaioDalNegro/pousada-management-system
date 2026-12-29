package com.caiodalnegro.pousada.security;

import org.springframework.core.convert.converter.Converter;
import org.springframework.security.authentication.InsufficientAuthenticationException;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;

import com.caiodalnegro.pousada.entity.Funcionario;
import com.caiodalnegro.pousada.repository.FuncionarioRepository;

/**
 * Define as permissões de cada requisição a partir do cadastro atual do funcionário.
 */
@Component
public class FuncionarioJwtConverter implements Converter<Jwt, JwtAuthenticationToken> {

	private final FuncionarioRepository funcionarioRepository;

	public FuncionarioJwtConverter(FuncionarioRepository funcionarioRepository) {
		this.funcionarioRepository = funcionarioRepository;
	}

	@Override
	public JwtAuthenticationToken convert(Jwt jwt) {
		Funcionario funcionario = funcionarioRepository.findById(Long.valueOf(jwt.getSubject()))
				.filter(Funcionario::isAtivo)
				.orElseThrow(() -> new InsufficientAuthenticationException("Conta indisponível"));

		return new JwtAuthenticationToken(jwt,
				AuthorityUtils.createAuthorityList("ROLE_" + funcionario.getPerfil().name()));
	}

}

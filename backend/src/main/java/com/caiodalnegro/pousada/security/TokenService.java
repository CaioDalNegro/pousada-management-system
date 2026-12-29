package com.caiodalnegro.pousada.security;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

import com.caiodalnegro.pousada.config.JwtProperties;
import com.caiodalnegro.pousada.dto.LoginResponse;
import com.caiodalnegro.pousada.entity.Funcionario;

/** Gera os tokens de acesso. A validação é feita pelos filtros do Spring Security. */
@Service
public class TokenService {

	/** Identifica quem emitiu o token. */
	public static final String EMISSOR = "pousada-api";

	/** Nome do campo do token que guarda o perfil do funcionário. */
	public static final String CLAIM_PERFIL = "perfil";

	private final JwtEncoder jwtEncoder;
	private final JwtProperties properties;

	public TokenService(JwtEncoder jwtEncoder, JwtProperties properties) {
		this.jwtEncoder = jwtEncoder;
		this.properties = properties;
	}

	public LoginResponse gerar(Funcionario funcionario) {
		// O JWT guarda as datas em segundos.
		Instant agora = Instant.now().truncatedTo(ChronoUnit.SECONDS);
		Instant expiraEm = agora.plus(properties.validade());

		// O conteúdo é legível por quem tem o token: não incluir dados sensíveis.
		JwtClaimsSet claims = JwtClaimsSet.builder()
				.issuer(EMISSOR)
				.subject(funcionario.getId().toString())
				.claim(CLAIM_PERFIL, funcionario.getPerfil().name())
				.issuedAt(agora)
				.expiresAt(expiraEm)
				.build();
		JwsHeader cabecalho = JwsHeader.with(MacAlgorithm.HS256).build();

		String token = jwtEncoder.encode(JwtEncoderParameters.from(cabecalho, claims)).getTokenValue();
		return new LoginResponse(token, expiraEm);
	}

}

package com.caiodalnegro.pousada.config;

import java.nio.charset.StandardCharsets;
import java.time.Duration;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Configuração dos tokens, lida de {@code app.jwt}.
 *
 * @param secret   chave que assina os tokens; quem a possui consegue forjar acessos
 * @param validade tempo de vida de cada token
 */
@ConfigurationProperties("app.jwt")
public record JwtProperties(String secret, Duration validade) {

	private static final int TAMANHO_MINIMO_BYTES = 32;

	/** Impede a aplicação de iniciar com uma chave ausente ou fraca. */
	public JwtProperties {
		if (secret == null || secret.getBytes(StandardCharsets.UTF_8).length < TAMANHO_MINIMO_BYTES) {
			throw new IllegalArgumentException(
					"JWT_SECRET deve ter pelo menos " + TAMANHO_MINIMO_BYTES + " caracteres.");
		}
	}

	@Override
	public String toString() {
		return "JwtProperties[secret=***, validade=" + validade + "]";
	}

}

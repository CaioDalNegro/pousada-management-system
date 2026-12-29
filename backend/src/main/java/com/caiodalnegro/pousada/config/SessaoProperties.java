package com.caiodalnegro.pousada.config;

import java.time.Duration;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Configuração das sessões do painel, lida de {@code app.sessao}.
 *
 * @param validade     tempo máximo até um novo login
 * @param cookieSeguro se o cookie só pode trafegar por HTTPS
 */
@ConfigurationProperties("app.sessao")
public record SessaoProperties(Duration validade, boolean cookieSeguro) {
}

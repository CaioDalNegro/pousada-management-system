package com.caiodalnegro.pousada.config;

import java.time.Duration;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Limite de tentativas de login sem sucesso, lido de {@code app.limite-login}.
 *
 * @param janela     período em que as tentativas são somadas, a partir da primeira
 * @param porEmailIp para o mesmo e-mail, vindas do mesmo IP
 * @param porIp      vindas do mesmo IP, para qualquer e-mail
 * @param porEmail   para o mesmo e-mail, vindas de qualquer IP
 */
@ConfigurationProperties("app.limite-login")
public record LimiteLoginProperties(Duration janela, int porEmailIp, int porIp, int porEmail) {
}

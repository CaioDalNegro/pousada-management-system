package com.caiodalnegro.pousada.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.util.StringUtils;

// Configurações para o administrador inicial, lidas do arquivo application.properties.
@ConfigurationProperties("app.admin-inicial")
public record AdminInicialProperties(String nome, String email, String senha) {

	// Retorna true se todas as propriedades obrigatórias estiverem preenchidas.
	public boolean preenchido() {
		return StringUtils.hasText(nome) && StringUtils.hasText(email) && StringUtils.hasText(senha);
	}

	/** O toString padrão do record incluiria a senha, que poderia acabar nos logs. */
	@Override
	public String toString() {
		return "AdminInicialProperties[nome=" + nome + ", email=" + email + ", senha=***]";
	}

}

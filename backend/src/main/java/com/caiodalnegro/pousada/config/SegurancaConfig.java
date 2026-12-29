package com.caiodalnegro.pousada.config;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * Configurações de segurança da aplicação.
 *
 * <p>{@code @Configuration} indica ao Spring que esta classe define beans: objetos que ele
 * cria uma única vez e entrega a quem precisar. As regras de login entrarão aqui.
 */
@Configuration
// Ativa a leitura de app.admin-inicial e disponibiliza o resultado como um bean.
@EnableConfigurationProperties(AdminInicialProperties.class)
public class SegurancaConfig {

	/**
	 * Gera e confere os hashes das senhas.
	 *
	 * <p>BCrypt é lento de propósito, para dificultar a tentativa de muitas senhas, e inclui um
	 * salt aleatório: duas senhas iguais geram hashes diferentes. Por isso, a conferência é feita
	 * com {@code matches(senha, hash)}, nunca comparando dois hashes.
	 *
	 * <p>O retorno é a interface {@link PasswordEncoder}: trocar o algoritmo no futuro não exige
	 * alterar as classes que a utilizam.
	 */
	@Bean
	PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
	}

}

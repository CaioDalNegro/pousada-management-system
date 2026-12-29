package com.caiodalnegro.pousada.config;

import java.nio.charset.StandardCharsets;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.web.servlet.HandlerExceptionResolver;

import com.caiodalnegro.pousada.entity.Perfil;
import com.caiodalnegro.pousada.security.FuncionarioJwtConverter;
import com.caiodalnegro.pousada.security.TokenService;
import com.nimbusds.jose.jwk.source.ImmutableSecret;

import jakarta.servlet.DispatcherType;

/**
 * Configurações de segurança da aplicação.
 *
 * <p>{@code @Configuration} indica ao Spring que esta classe define beans: objetos que ele
 * cria uma única vez e entrega a quem precisar.
 */
@Configuration
// Ativa a leitura das propriedades e disponibiliza cada record como um bean.
@EnableConfigurationProperties({ AdminInicialProperties.class, JwtProperties.class, LimiteLoginProperties.class,
		SessaoProperties.class })
public class SegurancaConfig {

	/**
	 * Regras aplicadas a toda requisição, antes de ela chegar aos controllers.
	 *
	 * <p>Os erros dos filtros são encaminhados ao ApiExceptionHandler, para que tenham o mesmo
	 * formato dos demais erros da API.
	 */
	@Bean
	SecurityFilterChain securityFilterChain(HttpSecurity http, FuncionarioJwtConverter jwtConverter,
			@Qualifier("handlerExceptionResolver") HandlerExceptionResolver resolver) throws Exception {
		AuthenticationEntryPoint naoAutenticado = (request, response, ex) -> resolver.resolveException(request,
				response, null, ex);
		AccessDeniedHandler acessoNegado = (request, response, ex) -> resolver.resolveException(request, response,
				null, ex);

		return http
				.authorizeHttpRequests(rotas -> rotas
						// Encaminhamento interno do servidor para a página de erro.
						.dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()
						.requestMatchers(HttpMethod.POST, "/api/auth/login").permitAll()
						// Identificam a sessão pelo cookie, pois o token de acesso pode já ter expirado.
						.requestMatchers(HttpMethod.POST, "/api/auth/renovacao", "/api/auth/logout").permitAll()
						.requestMatchers(HttpMethod.GET, "/actuator/health").permitAll()
						// A ordem importa: vale a primeira regra que combinar com a requisição.
						.requestMatchers(HttpMethod.GET, "/api/acomodacoes", "/api/acomodacoes/*").permitAll()
						.requestMatchers("/api/acomodacoes/**").hasRole(Perfil.ADMIN.name())
						.requestMatchers("/api/funcionarios/**").hasRole(Perfil.ADMIN.name())
						// Bloqueado por padrão: uma rota nova nasce protegida.
						.anyRequest().authenticated())
				// Lê e valida o token do cabeçalho "Authorization: Bearer".
				.oauth2ResourceServer(servidor -> servidor
						.jwt(jwt -> jwt.jwtAuthenticationConverter(jwtConverter))
						.authenticationEntryPoint(naoAutenticado)
						.accessDeniedHandler(acessoNegado))
				.exceptionHandling(erros -> erros
						.authenticationEntryPoint(naoAutenticado)
						.accessDeniedHandler(acessoNegado))
				// O servidor não guarda sessão: cada requisição se identifica pelo token.
				.sessionManagement(sessao -> sessao.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
				// CSRF explora cookies enviados automaticamente por outros sites. Aqui as rotas usam um
				// cabeçalho, e o cookie da sessão é SameSite=Strict e só chega a /api/auth.
				.csrf(AbstractHttpConfigurer::disable)
				.logout(AbstractHttpConfigurer::disable)
				.build();
	}

	/** Usa o FuncionarioDetailsService e o PasswordEncoder para conferir as credenciais no login. */
	@Bean
	AuthenticationManager authenticationManager(AuthenticationConfiguration configuration) throws Exception {
		return configuration.getAuthenticationManager();
	}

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

	/** Assina os tokens gerados no login. */
	@Bean
	JwtEncoder jwtEncoder(JwtProperties properties) {
		return new NimbusJwtEncoder(new ImmutableSecret<>(chave(properties)));
	}

	/** Confere assinatura, validade e emissor dos tokens recebidos. */
	@Bean
	JwtDecoder jwtDecoder(JwtProperties properties) {
		NimbusJwtDecoder decoder = NimbusJwtDecoder.withSecretKey(chave(properties))
				.macAlgorithm(MacAlgorithm.HS256)
				.build();
		decoder.setJwtValidator(JwtValidators.createDefaultWithIssuer(TokenService.EMISSOR));
		return decoder;
	}

	private SecretKey chave(JwtProperties properties) {
		return new SecretKeySpec(properties.secret().getBytes(StandardCharsets.UTF_8), "HmacSHA256");
	}

}

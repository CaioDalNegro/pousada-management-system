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
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.web.servlet.HandlerExceptionResolver;

import com.caiodalnegro.pousada.entity.Perfil;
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
@EnableConfigurationProperties({ AdminInicialProperties.class, JwtProperties.class })
public class SegurancaConfig {

	/**
	 * Regras aplicadas a toda requisição, antes de ela chegar aos controllers.
	 *
	 * <p>Os erros dos filtros são encaminhados ao ApiExceptionHandler, para que tenham o mesmo
	 * formato dos demais erros da API.
	 */
	@Bean
	SecurityFilterChain securityFilterChain(HttpSecurity http,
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
						.requestMatchers(HttpMethod.GET, "/actuator/health").permitAll()
						// A ordem importa: vale a primeira regra que combinar com a requisição.
						.requestMatchers(HttpMethod.GET, "/api/acomodacoes", "/api/acomodacoes/*").permitAll()
						.requestMatchers("/api/acomodacoes/**").hasRole(Perfil.ADMIN.name())
						// Bloqueado por padrão: uma rota nova nasce protegida.
						.anyRequest().authenticated())
				// Lê e valida o token do cabeçalho "Authorization: Bearer".
				.oauth2ResourceServer(servidor -> servidor
						.jwt(jwt -> jwt.jwtAuthenticationConverter(jwtAuthenticationConverter()))
						.authenticationEntryPoint(naoAutenticado)
						.accessDeniedHandler(acessoNegado))
				.exceptionHandling(erros -> erros
						.authenticationEntryPoint(naoAutenticado)
						.accessDeniedHandler(acessoNegado))
				// O servidor não guarda sessão: cada requisição se identifica pelo token.
				.sessionManagement(sessao -> sessao.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
				// CSRF explora cookies enviados automaticamente; aqui o token vai em um cabeçalho.
				// Reavaliar quando o refresh token em cookie for adicionado.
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

	/** Transforma o campo "perfil" do token em uma permissão, como ROLE_ADMIN. */
	private JwtAuthenticationConverter jwtAuthenticationConverter() {
		JwtGrantedAuthoritiesConverter perfis = new JwtGrantedAuthoritiesConverter();
		perfis.setAuthoritiesClaimName(TokenService.CLAIM_PERFIL);
		perfis.setAuthorityPrefix("ROLE_");

		JwtAuthenticationConverter converter = new JwtAuthenticationConverter();
		converter.setJwtGrantedAuthoritiesConverter(perfis);
		return converter;
	}

	private SecretKey chave(JwtProperties properties) {
		return new SecretKeySpec(properties.secret().getBytes(StandardCharsets.UTF_8), "HmacSHA256");
	}

}

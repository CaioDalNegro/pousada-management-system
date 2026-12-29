package com.caiodalnegro.pousada.service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Clock;
import java.util.Base64;
import java.util.HexFormat;

import org.springframework.security.authentication.InsufficientAuthenticationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.caiodalnegro.pousada.config.SessaoProperties;
import com.caiodalnegro.pousada.entity.Funcionario;
import com.caiodalnegro.pousada.entity.Sessao;
import com.caiodalnegro.pousada.repository.SessaoRepository;

/**
 * Mantém a equipe conectada depois que o token de acesso, de curta duração, expira.
 *
 * <p>Diferente do JWT, a sessão existe no banco e por isso pode ser encerrada a qualquer momento.
 */
@Service
public class SessaoService {

	private static final int TAMANHO_TOKEN_BYTES = 32;

	private final SessaoRepository sessaoRepository;
	private final SessaoProperties properties;
	private final Clock relogio;
	private final SecureRandom aleatorio = new SecureRandom();

	public SessaoService(SessaoRepository sessaoRepository, SessaoProperties properties, Clock relogio) {
		this.sessaoRepository = sessaoRepository;
		this.properties = properties;
		this.relogio = relogio;
	}

	/** Devolve o token da sessão, que só é conhecido neste momento: o banco guarda apenas o hash. */
	@Transactional
	public String abrir(Funcionario funcionario) {
		// Aproveita o login para descartar as sessões vencidas.
		sessaoRepository.deleteByExpiraEmBefore(relogio.instant());

		byte[] bytes = new byte[TAMANHO_TOKEN_BYTES];
		aleatorio.nextBytes(bytes);
		String token = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
		sessaoRepository.save(new Sessao(funcionario, gerarHash(token), relogio.instant().plus(properties.validade())));
		return token;
	}

	/** @param token valor do cookie, ou null se ele não foi enviado */
	@Transactional(readOnly = true)
	public Funcionario buscarFuncionario(String token) {
		if (token == null) {
			throw new InsufficientAuthenticationException("Sessão ausente");
		}
		return sessaoRepository.findByTokenHashAndExpiraEmAfter(gerarHash(token), relogio.instant())
				.map(Sessao::getFuncionario)
				.filter(Funcionario::isAtivo)
				.orElseThrow(() -> new InsufficientAuthenticationException("Sessão encerrada"));
	}

	/** Não faz nada se a sessão já não existir. */
	@Transactional
	public void encerrar(String token) {
		if (token != null) {
			sessaoRepository.deleteByTokenHash(gerarHash(token));
		}
	}

	@Transactional
	public void encerrarTodas(Long funcionarioId) {
		sessaoRepository.deleteByFuncionarioId(funcionarioId);
	}

	/** Mantém somente a sessão atual, se houver uma. */
	@Transactional
	public void encerrarOutras(Long funcionarioId, String tokenAtual) {
		if (tokenAtual == null) {
			encerrarTodas(funcionarioId);
			return;
		}
		sessaoRepository.deleteByFuncionarioIdAndTokenHashNot(funcionarioId, gerarHash(tokenAtual));
	}

	// Um hash rápido basta: o token é aleatório e longo, impossível de adivinhar por tentativas.
	private String gerarHash(String token) {
		try {
			MessageDigest sha256 = MessageDigest.getInstance("SHA-256");
			return HexFormat.of().formatHex(sha256.digest(token.getBytes(StandardCharsets.UTF_8)));
		}
		catch (NoSuchAlgorithmException ex) {
			throw new IllegalStateException("SHA-256 é obrigatório em toda instalação do Java", ex);
		}
	}

}

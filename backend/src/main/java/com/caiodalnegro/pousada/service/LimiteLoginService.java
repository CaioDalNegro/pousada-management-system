package com.caiodalnegro.pousada.service;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.caiodalnegro.pousada.config.LimiteLoginProperties;
import com.caiodalnegro.pousada.entity.Funcionario;
import com.caiodalnegro.pousada.exception.LimiteExcedidoException;

/**
 * Dificulta adivinhar senhas, limitando as tentativas de login sem sucesso.
 *
 * <p>As contagens ficam na memória: reiniciar a API as apaga, e cada instância teria as suas.
 * Os métodos são {@code synchronized} porque várias requisições chegam ao mesmo tempo.
 */
@Service
public class LimiteLoginService {

	private static final Logger log = LoggerFactory.getLogger(LimiteLoginService.class);

	/** O que está sendo contado. Um campo null significa "qualquer". */
	private record Chave(String email, String ip) {
	}

	private static class Contagem {

		private final Instant expiraEm;
		private int tentativas;

		private Contagem(Instant expiraEm) {
			this.expiraEm = expiraEm;
		}

	}

	private final LimiteLoginProperties properties;
	private final Clock relogio;
	// Mantém a ordem de inclusão, que é também a de vencimento, pois a janela é sempre a mesma.
	private final Map<Chave, Contagem> contagens = new LinkedHashMap<>();

	public LimiteLoginService(LimiteLoginProperties properties, Clock relogio) {
		this.properties = properties;
		this.relogio = relogio;
	}

	/**
	 * Conta a tentativa antes de a senha ser conferida. Se fosse depois, muitas requisições
	 * simultâneas passariam antes de a contagem subir.
	 *
	 * @throws LimiteExcedidoException se algum limite já foi atingido; nesse caso, nada é contado
	 */
	public synchronized void registrar(String email, String ip) {
		Instant agora = relogio.instant();
		descartarVencidas(agora);

		Map<Chave, Integer> limites = limites(email, ip);
		limites.forEach((chave, limite) -> {
			Contagem contagem = contagens.get(chave);
			if (contagem != null && contagem.tentativas >= limite) {
				throw new LimiteExcedidoException(Duration.between(agora, contagem.expiraEm));
			}
		});
		limites.forEach((chave, limite) -> {
			Contagem contagem = contagens.computeIfAbsent(chave,
					nova -> new Contagem(agora.plus(properties.janela())));
			contagem.tentativas++;
			if (contagem.tentativas == limite) {
				log.warn("Limite de tentativas de login atingido (ip={})", ip);
			}
		});
	}

	/** A senha estava certa: esquece os erros da pessoa neste IP. */
	public synchronized void confirmarSucesso(String email, String ip) {
		// As contagens mais amplas só perdem esta tentativa. Se fossem zeradas, quem tem uma conta
		// poderia entrar nela de tempos em tempos para continuar atacando as outras.
		desfazer(email, ip);
		contagens.remove(new Chave(Funcionario.normalizarEmail(email), ip));
	}

	/** Desconta uma tentativa que não chegou a ser avaliada, como em uma falha do banco. */
	public synchronized void desfazer(String email, String ip) {
		limites(email, ip).keySet().forEach(chave -> {
			Contagem contagem = contagens.get(chave);
			if (contagem != null && contagem.tentativas > 0) {
				contagem.tentativas--;
			}
		});
	}

	/** Libera quem esqueceu a senha e acabou de receber uma nova do administrador. */
	public synchronized void liberar(String email) {
		String normalizado = Funcionario.normalizarEmail(email);
		contagens.keySet().removeIf(chave -> normalizado.equals(chave.email()));
	}

	private Map<Chave, Integer> limites(String email, String ip) {
		String normalizado = Funcionario.normalizarEmail(email);
		return Map.of(
				new Chave(normalizado, ip), properties.porEmailIp(),
				new Chave(null, ip), properties.porIp(),
				new Chave(normalizado, null), properties.porEmail());
	}

	private void descartarVencidas(Instant agora) {
		var iterador = contagens.values().iterator();
		while (iterador.hasNext() && !iterador.next().expiraEm.isAfter(agora)) {
			iterador.remove();
		}
	}

}

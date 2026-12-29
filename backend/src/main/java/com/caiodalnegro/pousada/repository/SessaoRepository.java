package com.caiodalnegro.pousada.repository;

import java.time.Instant;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.caiodalnegro.pousada.entity.Sessao;

/** O Spring Data gera as consultas a partir dos nomes dos métodos. */
public interface SessaoRepository extends JpaRepository<Sessao, Long> {

	Optional<Sessao> findByTokenHashAndExpiraEmAfter(String tokenHash, Instant momento);

	void deleteByTokenHash(String tokenHash);

	void deleteByFuncionarioId(Long funcionarioId);

	void deleteByFuncionarioIdAndTokenHashNot(Long funcionarioId, String tokenHash);

	void deleteByExpiraEmBefore(Instant momento);

}

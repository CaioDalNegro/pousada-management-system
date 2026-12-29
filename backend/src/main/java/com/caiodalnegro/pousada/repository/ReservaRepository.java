package com.caiodalnegro.pousada.repository;

import java.time.LocalDate;
import java.util.Collection;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

import com.caiodalnegro.pousada.entity.Reserva;
import com.caiodalnegro.pousada.entity.StatusReserva;

import jakarta.persistence.LockModeType;

/** O Spring Data gera as consultas a partir dos nomes dos métodos. */
public interface ReservaRepository extends JpaRepository<Reserva, Long> {

	/** Bloqueia a reserva até o fim da transação, para que duas mudanças de status não se cruzem. */
	@Lock(LockModeType.PESSIMISTIC_WRITE)
	Optional<Reserva> findWithLockById(Long id);

	// Traz os registros relacionados na mesma consulta, em vez de uma consulta para cada reserva.
	@EntityGraph(attributePaths = { "acomodacao", "hospede", "criadoPor" })
	Page<Reserva> findByStatusInAndDataEntradaLessThanEqualAndDataSaidaGreaterThanEqual(
			Collection<StatusReserva> status, LocalDate ate, LocalDate de, Pageable pageable);

	/** Dois períodos se sobrepõem quando cada um começa antes de o outro terminar. */
	boolean existsByAcomodacaoIdAndStatusInAndDataEntradaBeforeAndDataSaidaAfter(Long acomodacaoId,
			Collection<StatusReserva> status, LocalDate saida, LocalDate entrada);

	boolean existsByAcomodacaoIdAndStatusIn(Long acomodacaoId, Collection<StatusReserva> status);

}

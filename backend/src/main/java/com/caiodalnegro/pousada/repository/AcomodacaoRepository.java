package com.caiodalnegro.pousada.repository;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import com.caiodalnegro.pousada.entity.Acomodacao;
import com.caiodalnegro.pousada.entity.SituacaoAcomodacao;
import com.caiodalnegro.pousada.entity.StatusReserva;

import jakarta.persistence.LockModeType;

/** O Spring Data gera as consultas a partir dos nomes dos métodos. */
public interface AcomodacaoRepository extends JpaRepository<Acomodacao, Long> {

	List<Acomodacao> findAllByOrderByNome();

	List<Acomodacao> findBySituacaoOrderByNome(SituacaoAcomodacao situacao);

	Optional<Acomodacao> findByIdAndSituacao(Long id, SituacaoAcomodacao situacao);

	Optional<Acomodacao> findByNome(String nome);

	/** Bloqueia a acomodação até o fim da transação, para que reservas e desativação não se cruzem. */
	@Lock(LockModeType.PESSIMISTIC_WRITE)
	Optional<Acomodacao> findWithLockById(Long id);

	/** Acomodações que comportam os hóspedes e não têm reserva sobreposta ao período. */
	@Query("""
			SELECT a FROM Acomodacao a
			WHERE a.situacao = :situacao AND a.capacidade >= :hospedes
			  AND NOT EXISTS (
			      SELECT r.id FROM Reserva r
			      WHERE r.acomodacao = a AND r.status IN :ocupam
			        AND r.dataEntrada < :saida AND r.dataSaida > :entrada)
			ORDER BY a.nome""")
	List<Acomodacao> buscarDisponiveis(SituacaoAcomodacao situacao, int hospedes, Collection<StatusReserva> ocupam,
			LocalDate entrada, LocalDate saida);

}

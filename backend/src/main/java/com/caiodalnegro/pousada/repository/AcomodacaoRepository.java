package com.caiodalnegro.pousada.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.caiodalnegro.pousada.entity.Acomodacao;
import com.caiodalnegro.pousada.entity.SituacaoAcomodacao;

/** O Spring Data gera as consultas a partir dos nomes dos métodos. */
public interface AcomodacaoRepository extends JpaRepository<Acomodacao, Long> {

	List<Acomodacao> findAllByOrderByNome();

	List<Acomodacao> findBySituacaoOrderByNome(SituacaoAcomodacao situacao);

	Optional<Acomodacao> findByIdAndSituacao(Long id, SituacaoAcomodacao situacao);

	Optional<Acomodacao> findByNome(String nome);

}

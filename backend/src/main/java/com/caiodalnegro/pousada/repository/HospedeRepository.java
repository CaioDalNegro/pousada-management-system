package com.caiodalnegro.pousada.repository;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.caiodalnegro.pousada.entity.Hospede;

/** O Spring Data gera as consultas a partir dos nomes dos métodos. */
public interface HospedeRepository extends JpaRepository<Hospede, Long> {

	Optional<Hospede> findByDocumento(String documento);

	Page<Hospede> findByNomeContainingIgnoreCase(String nome, Pageable pageable);

	Page<Hospede> findByNomeContainingIgnoreCaseOrDocumentoContaining(String nome, String documento,
			Pageable pageable);

}

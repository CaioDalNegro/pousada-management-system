package com.caiodalnegro.pousada.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

import com.caiodalnegro.pousada.entity.Funcionario;
import com.caiodalnegro.pousada.entity.Perfil;

import jakarta.persistence.LockModeType;

// Interface de repositório para a entidade Funcionario, fornecendo métodos para operações de banco de dados.
public interface FuncionarioRepository extends JpaRepository<Funcionario, Long> {

	Optional<Funcionario> findByEmail(String email); // Retorna um funcionário pelo e-mail, se existir.
	boolean existsByPerfil(Perfil perfil); // Retorna true se houver um funcionário com o perfil especificado.
	List<Funcionario> findAllByOrderByNomeAscIdAsc(); // Retorna todos os funcionários em ordem alfabética.

	// Retorna os funcionários ativos do perfil e os bloqueia até o fim da transação.
	// A ordem fixa evita que duas transações fiquem esperando uma pela outra.
	@Lock(LockModeType.PESSIMISTIC_WRITE)
	List<Funcionario> findWithLockByPerfilAndAtivoTrueOrderById(Perfil perfil);

}

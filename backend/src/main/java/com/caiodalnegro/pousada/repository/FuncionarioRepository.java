package com.caiodalnegro.pousada.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.caiodalnegro.pousada.entity.Funcionario;
import com.caiodalnegro.pousada.entity.Perfil;

// Interface de repositório para a entidade Funcionario, fornecendo métodos para operações de banco de dados.
public interface FuncionarioRepository extends JpaRepository<Funcionario, Long> {

	Optional<Funcionario> findByEmail(String email); // Retorna um funcionário pelo e-mail, se existir.
	boolean existsByPerfil(Perfil perfil); // Retorna true se houver um funcionário com o perfil especificado.

}

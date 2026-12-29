package com.caiodalnegro.pousada.repository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import com.caiodalnegro.pousada.TestcontainersConfiguration;
import com.caiodalnegro.pousada.entity.Funcionario;
import com.caiodalnegro.pousada.entity.Perfil;

@ActiveProfiles("test")
@Import(TestcontainersConfiguration.class)
@SpringBootTest
@Transactional
class FuncionarioRepositoryTests {

	@Autowired
	private FuncionarioRepository repository;

	@Test
	@DisplayName("Encontra o funcionário pelo e-mail sem diferenciar maiúsculas")
	void encontraPorEmailNormalizado() {
		repository.saveAndFlush(novoFuncionario("  Ana@Teste.com "));

		assertThat(repository.findByEmail(Funcionario.normalizarEmail("ANA@teste.com")))
				.hasValueSatisfying(funcionario -> {
					assertThat(funcionario.getEmail()).isEqualTo("ana@teste.com");
					assertThat(funcionario.isAtivo()).isTrue();
					assertThat(funcionario.getCriadoEm()).isNotNull();
				});
	}

	@Test
	@DisplayName("Recusa e-mail repetido")
	void recusaEmailRepetido() {
		repository.saveAndFlush(novoFuncionario("ana@teste.com"));

		assertThatThrownBy(() -> repository.saveAndFlush(novoFuncionario("ANA@teste.com")))
				.isInstanceOf(DataIntegrityViolationException.class)
				.hasMessageContaining("uk_funcionario_email");
	}

	private Funcionario novoFuncionario(String email) {
		return new Funcionario("Ana", email, "hash", Perfil.RECEPCIONISTA);
	}

}

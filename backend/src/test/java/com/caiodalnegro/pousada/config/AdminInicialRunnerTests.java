package com.caiodalnegro.pousada.config;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import com.caiodalnegro.pousada.TestcontainersConfiguration;
import com.caiodalnegro.pousada.entity.Funcionario;
import com.caiodalnegro.pousada.entity.Perfil;
import com.caiodalnegro.pousada.repository.FuncionarioRepository;

@ActiveProfiles("test")
@Import(TestcontainersConfiguration.class)
@SpringBootTest
@Transactional
class AdminInicialRunnerTests {

	private static final String SENHA = "Senha-de-teste-1";

	@Autowired
	private FuncionarioRepository repository;

	@Autowired
	private PasswordEncoder passwordEncoder;

	@Test
	@DisplayName("Cria o administrador com a senha em hash")
	void criaAdministrador() {
		executarCom(new AdminInicialProperties("Admin", "admin@teste.com", SENHA));

		Funcionario admin = repository.findByEmail("admin@teste.com").orElseThrow();
		assertThat(admin.getPerfil()).isEqualTo(Perfil.ADMIN);
		assertThat(admin.getSenhaHash()).isNotEqualTo(SENHA);
		assertThat(passwordEncoder.matches(SENHA, admin.getSenhaHash())).isTrue();
	}

	@Test
	@DisplayName("Não cria outro administrador quando já existe um")
	void naoDuplicaAdministrador() {
		executarCom(new AdminInicialProperties("Admin", "admin@teste.com", SENHA));
		executarCom(new AdminInicialProperties("Outro", "outro@teste.com", SENHA));

		assertThat(repository.count()).isEqualTo(1);
	}

	@Test
	@DisplayName("Não cria ninguém quando faltam dados na configuração")
	void ignoraConfiguracaoIncompleta() {
		executarCom(new AdminInicialProperties("Admin", "admin@teste.com", ""));

		assertThat(repository.count()).isZero();
	}

	private void executarCom(AdminInicialProperties properties) {
		new AdminInicialRunner(properties, repository, passwordEncoder).run(null);
	}

}

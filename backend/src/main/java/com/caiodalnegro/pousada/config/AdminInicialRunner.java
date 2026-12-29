package com.caiodalnegro.pousada.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.caiodalnegro.pousada.entity.Funcionario;
import com.caiodalnegro.pousada.entity.Perfil;
import com.caiodalnegro.pousada.repository.FuncionarioRepository;

/**
 * Cria o primeiro administrador ao iniciar a aplicação.
 */
@Component
public class AdminInicialRunner implements ApplicationRunner {

	private static final Logger log = LoggerFactory.getLogger(AdminInicialRunner.class);	// Para registrar mensagens no log da aplicação.

	private final AdminInicialProperties properties;											// Para ler as propriedades ADMIN_NOME, ADMIN_EMAIL e ADMIN_SENHA do application.properties.
	private final FuncionarioRepository funcionarioRepository;									// Para salvar o administrador no banco.
	private final PasswordEncoder passwordEncoder;												// Para gerar o hash da senha, que é o que vai para o banco.

	/**
	 * Injeção de dependências pelo construtor: o Spring fornece os três objetos.
	 * Também permite que os testes criem esta classe com outros dados.
	 */
	public AdminInicialRunner(AdminInicialProperties properties, FuncionarioRepository funcionarioRepository,
			PasswordEncoder passwordEncoder) {
		this.properties = properties;
		this.funcionarioRepository = funcionarioRepository;
		this.passwordEncoder = passwordEncoder;
	}

	// Executa a criação do administrador inicial, se necessário.
	@Override
	public void run(ApplicationArguments args) {
		// Reiniciar a API não duplica o administrador.
		if (funcionarioRepository.existsByPerfil(Perfil.ADMIN)) {
			return;
		}
		// Apenas avisa, sem impedir a inicialização.
		if (!properties.preenchido()) {
			log.warn("Nenhum administrador cadastrado. Defina ADMIN_NOME, ADMIN_EMAIL e ADMIN_SENHA e reinicie.");
			return;
		}

		// O banco recebe apenas o hash, nunca a senha original.
		String senhaHash = passwordEncoder.encode(properties.senha());
		Funcionario admin = funcionarioRepository
				.save(new Funcionario(properties.nome(), properties.email(), senhaHash, Perfil.ADMIN));
		// Registra só o id, para não expor dados pessoais nos logs.
		log.info("Administrador inicial criado (id={}).", admin.getId());
	}

}

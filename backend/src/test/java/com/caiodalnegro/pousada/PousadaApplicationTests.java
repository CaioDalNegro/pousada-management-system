package com.caiodalnegro.pousada;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

// O perfil "test" impede que as configurações de desenvolvimento (.env) sejam carregadas.
@ActiveProfiles("test")
@Import(TestcontainersConfiguration.class)
@SpringBootTest
class PousadaApplicationTests {

	/** Falha se a aplicação não iniciar ou não conseguir conectar ao banco. */
	@Test
	void contextLoads() {
	}

}

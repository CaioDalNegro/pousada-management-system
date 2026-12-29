package com.caiodalnegro.pousada.config;

import java.time.Clock;
import java.time.ZoneId;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Define o fuso da pousada, para que "hoje" não dependa do fuso do servidor. */
@Configuration
public class RelogioConfig {

	@Bean
	Clock relogio() {
		return Clock.system(ZoneId.of("America/Sao_Paulo"));
	}

}

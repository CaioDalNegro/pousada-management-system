package com.caiodalnegro.pousada.entity;

/** Nível de acesso do funcionário ao painel interno. */
public enum Perfil {
	ADMIN,				// Acesso total, incluindo funcionários e acomodações.
	RECEPCIONISTA 		//Hóspedes, reservas, check-in e check-out.
}

package com.caiodalnegro.pousada.entity;

import java.util.Set;

/** Etapa em que a reserva se encontra. */
public enum StatusReserva {
	CONFIRMADA,		// Aguardando a chegada do hóspede.
	HOSPEDADA,		// Entre o check-in e o check-out.
	FINALIZADA,		// Check-out realizado.
	CANCELADA;		// Cancelada antes do check-in.

	/** Status que ocupam as datas da acomodação, os mesmos da restrição do banco. */
	public static final Set<StatusReserva> EM_ABERTO = Set.of(CONFIRMADA, HOSPEDADA);

}

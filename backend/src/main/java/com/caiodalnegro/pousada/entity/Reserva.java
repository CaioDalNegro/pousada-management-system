package com.caiodalnegro.pousada.entity;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

import org.hibernate.annotations.CreationTimestamp;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/** Período em que uma acomodação fica reservada para um hóspede. */
@Entity
@Table(name = "reserva")
public class Reserva {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	// LAZY busca o registro relacionado somente quando ele é usado.
	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "acomodacao_id", nullable = false, updatable = false)
	private Acomodacao acomodacao;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "hospede_id", nullable = false, updatable = false)
	private Hospede hospede;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "criado_por_id", nullable = false, updatable = false)
	private Funcionario criadoPor;

	@Column(name = "data_entrada", nullable = false)
	private LocalDate dataEntrada;

	@Column(name = "data_saida", nullable = false)
	private LocalDate dataSaida;

	@Column(name = "quantidade_hospedes", nullable = false)
	private int quantidadeHospedes;

	/** Cópia do preço no momento da reserva: reajustes futuros não a afetam. */
	@Column(name = "valor_diaria", nullable = false, precision = 10, scale = 2)
	private BigDecimal valorDiaria;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 20)
	private StatusReserva status;

	@Column(name = "checkin_em")
	private Instant checkinEm;

	@Column(name = "checkout_em")
	private Instant checkoutEm;

	@Column(name = "cancelada_em")
	private Instant canceladaEm;

	@Column(name = "motivo_cancelamento")
	private String motivoCancelamento;

	private String observacoes;

	@CreationTimestamp
	@Column(name = "criado_em", nullable = false, updatable = false)
	private Instant criadoEm;

	/** Exigido pelo JPA para recriar o objeto a partir do banco. */
	protected Reserva() {
	}

	/** Cria uma reserva confirmada, com o preço atual da acomodação. */
	public Reserva(Acomodacao acomodacao, Hospede hospede, Funcionario criadoPor, LocalDate dataEntrada,
			LocalDate dataSaida, int quantidadeHospedes, String observacoes) {
		this.acomodacao = acomodacao;
		this.hospede = hospede;
		this.criadoPor = criadoPor;
		this.dataEntrada = dataEntrada;
		this.dataSaida = dataSaida;
		this.quantidadeHospedes = quantidadeHospedes;
		this.valorDiaria = acomodacao.getValorDiaria();
		this.observacoes = observacoes == null || observacoes.isBlank() ? null : observacoes.strip();
		this.status = StatusReserva.CONFIRMADA;
	}

	public void registrarCheckin(Instant momento) {
		this.status = StatusReserva.HOSPEDADA;
		this.checkinEm = momento;
	}

	public void registrarCheckout(Instant momento) {
		this.status = StatusReserva.FINALIZADA;
		this.checkoutEm = momento;
	}

	public void cancelar(String motivo, Instant momento) {
		this.status = StatusReserva.CANCELADA;
		this.motivoCancelamento = motivo.strip();
		this.canceladaEm = momento;
	}

	public long getNoites() {
		return ChronoUnit.DAYS.between(dataEntrada, dataSaida);
	}

	public BigDecimal getValorTotal() {
		return valorDiaria.multiply(BigDecimal.valueOf(getNoites()));
	}

	public Long getId() {
		return id;
	}

	public Acomodacao getAcomodacao() {
		return acomodacao;
	}

	public Hospede getHospede() {
		return hospede;
	}

	public Funcionario getCriadoPor() {
		return criadoPor;
	}

	public LocalDate getDataEntrada() {
		return dataEntrada;
	}

	public LocalDate getDataSaida() {
		return dataSaida;
	}

	public int getQuantidadeHospedes() {
		return quantidadeHospedes;
	}

	public BigDecimal getValorDiaria() {
		return valorDiaria;
	}

	public StatusReserva getStatus() {
		return status;
	}

	public Instant getCheckinEm() {
		return checkinEm;
	}

	public Instant getCheckoutEm() {
		return checkoutEm;
	}

	public Instant getCanceladaEm() {
		return canceladaEm;
	}

	public String getMotivoCancelamento() {
		return motivoCancelamento;
	}

	public String getObservacoes() {
		return observacoes;
	}

	public Instant getCriadoEm() {
		return criadoEm;
	}

}

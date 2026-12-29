package com.caiodalnegro.pousada.entity;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalTime;

import org.hibernate.annotations.CreationTimestamp;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** Unidade que pode ser reservada, como um quarto ou chalé. */
@Entity
@Table(name = "acomodacao")
public class Acomodacao {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false, length = 80)
	private String nome;

	@Column(nullable = false)
	private String descricao;

	@Column(name = "foto_url", length = 500)
	private String fotoUrl;

	@Column(nullable = false)
	private int capacidade;

	// BigDecimal evita os erros de arredondamento do double em valores monetários.
	@Column(name = "valor_diaria", nullable = false, precision = 10, scale = 2)
	private BigDecimal valorDiaria;

	@Column(name = "horario_checkin", nullable = false)
	private LocalTime horarioCheckin;

	@Column(name = "horario_checkout", nullable = false)
	private LocalTime horarioCheckout;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 20)
	private SituacaoAcomodacao situacao;

	@CreationTimestamp
	@Column(name = "criado_em", nullable = false, updatable = false)
	private Instant criadoEm;

	/** Exigido pelo JPA para recriar o objeto a partir do banco. */
	protected Acomodacao() {
	}

	public Acomodacao(String nome, String descricao, String fotoUrl, int capacidade, BigDecimal valorDiaria,
			LocalTime horarioCheckin, LocalTime horarioCheckout, SituacaoAcomodacao situacao) {
		atualizar(nome, descricao, fotoUrl, capacidade, valorDiaria, horarioCheckin, horarioCheckout, situacao);
	}

	/** Substitui todos os dados editáveis. */
	public final void atualizar(String nome, String descricao, String fotoUrl, int capacidade,
			BigDecimal valorDiaria, LocalTime horarioCheckin, LocalTime horarioCheckout,
			SituacaoAcomodacao situacao) {
		this.nome = nome.strip();
		this.descricao = descricao.strip();
		this.fotoUrl = fotoUrl;
		this.capacidade = capacidade;
		this.valorDiaria = valorDiaria;
		this.horarioCheckin = horarioCheckin;
		this.horarioCheckout = horarioCheckout;
		this.situacao = situacao;
	}

	/** Retira de uso sem apagar o histórico de reservas. */
	public void desativar() {
		this.situacao = SituacaoAcomodacao.INATIVA;
	}

	public Long getId() {
		return id;
	}

	public String getNome() {
		return nome;
	}

	public String getDescricao() {
		return descricao;
	}

	public String getFotoUrl() {
		return fotoUrl;
	}

	public int getCapacidade() {
		return capacidade;
	}

	public BigDecimal getValorDiaria() {
		return valorDiaria;
	}

	public LocalTime getHorarioCheckin() {
		return horarioCheckin;
	}

	public LocalTime getHorarioCheckout() {
		return horarioCheckout;
	}

	public SituacaoAcomodacao getSituacao() {
		return situacao;
	}

	public Instant getCriadoEm() {
		return criadoEm;
	}

}

package com.caiodalnegro.pousada.entity;

import java.time.Instant;

import org.hibernate.annotations.CreationTimestamp;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/** Login ativo de um funcionário em um navegador. */
@Entity
@Table(name = "sessao")
public class Sessao {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "funcionario_id", nullable = false, updatable = false)
	private Funcionario funcionario;

	@Column(name = "token_hash", nullable = false, updatable = false, length = 64)
	private String tokenHash;

	@Column(name = "expira_em", nullable = false, updatable = false)
	private Instant expiraEm;

	@CreationTimestamp
	@Column(name = "criado_em", nullable = false, updatable = false)
	private Instant criadoEm;

	/** Exigido pelo JPA para recriar o objeto a partir do banco. */
	protected Sessao() {
	}

	public Sessao(Funcionario funcionario, String tokenHash, Instant expiraEm) {
		this.funcionario = funcionario;
		this.tokenHash = tokenHash;
		this.expiraEm = expiraEm;
	}

	public Long getId() {
		return id;
	}

	public Funcionario getFuncionario() {
		return funcionario;
	}

	public String getTokenHash() {
		return tokenHash;
	}

	public Instant getExpiraEm() {
		return expiraEm;
	}

	public Instant getCriadoEm() {
		return criadoEm;
	}

}

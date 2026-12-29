package com.caiodalnegro.pousada.entity;

import java.time.Instant;
import java.util.Locale;

import org.hibernate.annotations.CreationTimestamp;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** Responsável pela reserva. Não possui acesso ao sistema. */
@Entity
@Table(name = "hospede")
public class Hospede {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false, length = 120)
	private String nome;

	/** CPF ou passaporte, sempre sem pontuação. */
	@Column(nullable = false, length = 20)
	private String documento;

	@Column(nullable = false, length = 20)
	private String telefone;

	@Column(length = 160)
	private String email;

	@CreationTimestamp
	@Column(name = "criado_em", nullable = false, updatable = false)
	private Instant criadoEm;

	/** Exigido pelo JPA para recriar o objeto a partir do banco. */
	protected Hospede() {
	}

	public Hospede(String nome, String documento, String telefone, String email) {
		atualizar(nome, documento, telefone, email);
	}

	/** Substitui todos os dados editáveis. O e-mail é opcional. */
	public final void atualizar(String nome, String documento, String telefone, String email) {
		this.nome = nome.strip();
		this.documento = normalizarDocumento(documento);
		this.telefone = telefone.strip();
		this.email = email == null || email.isBlank() ? null : email.strip().toLowerCase(Locale.ROOT);
	}

	/** Remove pontos, traços, barras e espaços, para que cada documento tenha uma única forma. */
	public static String normalizarDocumento(String documento) {
		return documento.replaceAll("[.\\-/\\s]", "").toUpperCase(Locale.ROOT);
	}

	public Long getId() {
		return id;
	}

	public String getNome() {
		return nome;
	}

	public String getDocumento() {
		return documento;
	}

	public String getTelefone() {
		return telefone;
	}

	public String getEmail() {
		return email;
	}

	public Instant getCriadoEm() {
		return criadoEm;
	}

}

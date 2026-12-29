package com.caiodalnegro.pousada.entity;

import java.time.Instant;
import java.util.Locale;

import org.hibernate.annotations.CreationTimestamp;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Pessoa da equipe com acesso ao painel interno.
 *
 * <p>Não possui setters: o estado muda por métodos que expressam a intenção,
 * como {@link #desativar()}.
 */
@Entity
@Table(name = "funcionario")
public class Funcionario {

	@Id														// Identificador único do funcionário, gerado automaticamente pelo banco.
	@GeneratedValue(strategy = GenerationType.IDENTITY)		// Geração automática de ID pelo banco de dados.
	private Long id;										// Identificador único do funcionário, gerado automaticamente pelo banco.

	@Column(nullable = false, length = 120)					// Nome completo do funcionário, não pode ser nulo e tem tamanho máximo de 120 caracteres.
	private String nome;									// Nome completo do funcionário.

	@Column(nullable = false, length = 160)					// E-mail do funcionário, não pode ser nulo e tem tamanho máximo de 160 caracteres.
	private String email;									// E-mail do funcionário.

	@Column(name = "senha_hash", nullable = false)			// Hash da senha do funcionário, não pode ser nulo.
	private String senhaHash;								// Hash da senha do funcionário.

	// STRING grava o nome do perfil. O padrão gravaria a posição no enum,
	// que mudaria de significado se os valores fossem reordenados.
	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 20)
	private Perfil perfil;

	@Column(nullable = false)
	private boolean ativo;

	@CreationTimestamp
	@Column(name = "criado_em", nullable = false, updatable = false)
	private Instant criadoEm;

	/** Exigido pelo JPA para recriar o objeto a partir do banco. */
	protected Funcionario() {
	}

	/**
	 * Cria um funcionário ativo.
	 */
	public Funcionario(String nome, String email, String senhaHash, Perfil perfil) {
		this.nome = nome.strip();
		this.email = normalizarEmail(email);
		this.senhaHash = senhaHash;
		this.perfil = perfil;
		this.ativo = true;
	}

	/** Padroniza o e-mail para gravação e busca, ignorando maiúsculas e espaços nas pontas. */
	public static String normalizarEmail(String email) {
		return email.strip().toLowerCase(Locale.ROOT);
	}

	public void atualizar(String nome, String email, Perfil perfil) {
		this.nome = nome.strip();
		this.email = normalizarEmail(email);
		this.perfil = perfil;
	}

	/** Recebe o hash, nunca a senha original. */
	public void alterarSenha(String senhaHash) {
		this.senhaHash = senhaHash;
	}

	/** Bloqueia o acesso sem apagar o histórico do funcionário. */
	public void desativar() {
		this.ativo = false;
	}

	public void ativar() {
		this.ativo = true;
	}

	public Long getId() {
		return id;
	}

	public String getNome() {
		return nome;
	}

	public String getEmail() {
		return email;
	}

	public String getSenhaHash() {
		return senhaHash;
	}

	public Perfil getPerfil() {
		return perfil;
	}

	public boolean isAtivo() {
		return ativo;
	}

	public Instant getCriadoEm() {
		return criadoEm;
	}

}

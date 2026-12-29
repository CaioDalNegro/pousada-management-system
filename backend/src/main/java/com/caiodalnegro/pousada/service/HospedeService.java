package com.caiodalnegro.pousada.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.caiodalnegro.pousada.dto.HospedeRequest;
import com.caiodalnegro.pousada.dto.HospedeResponse;
import com.caiodalnegro.pousada.dto.PaginaResponse;
import com.caiodalnegro.pousada.entity.Hospede;
import com.caiodalnegro.pousada.exception.ConflitoException;
import com.caiodalnegro.pousada.exception.RecursoNaoEncontradoException;
import com.caiodalnegro.pousada.repository.HospedeRepository;

/** Regras de cadastro e consulta dos hóspedes. */
@Service
public class HospedeService {

	// Repositório de hóspedes, para persistência e consulta.
	private final HospedeRepository hospedeRepository;

	// Construtor que injeta o repositório de hóspedes.
	public HospedeService(HospedeRepository hospedeRepository) {
		this.hospedeRepository = hospedeRepository;
	}

	// Listagem paginada de hóspedes, com busca por nome ou documento.
	public PaginaResponse<HospedeResponse> listar(String busca, int pagina, int tamanho) {
		// O id desempata nomes iguais, para que ninguém se repita ou suma entre as páginas.
		Pageable pageable = PageRequest.of(pagina, tamanho, Sort.by("nome", "id"));
		return PaginaResponse.de(buscarPagina(busca.strip(), pageable).map(HospedeResponse::de));
	}

	// Busca de um hóspede pelo id, lançando exceção se não encontrado.
	public HospedeResponse buscar(Long id) {
		return HospedeResponse.de(buscarEntidade(id));
	}

	// Criação de um novo hóspede, validando que o documento não esteja em uso.
	@Transactional
	public HospedeResponse criar(HospedeRequest request) {
		validarDocumentoDisponivel(request.documento(), null);
		Hospede hospede = new Hospede(request.nome(), request.documento(), request.telefone(), request.email());
		return HospedeResponse.de(hospedeRepository.save(hospede));
	}

	// Atualização de um hóspede existente, validando que o documento não esteja em uso por outro hóspede.
	@Transactional
	public HospedeResponse atualizar(Long id, HospedeRequest request) {
		Hospede hospede = buscarEntidade(id);
		validarDocumentoDisponivel(request.documento(), id);
		hospede.atualizar(request.nome(), request.documento(), request.telefone(), request.email());
		return HospedeResponse.de(hospede);
	}

	// Exclusão de um hóspede existente.
	private Page<Hospede> buscarPagina(String busca, Pageable pageable) {
		String documento = Hospede.normalizarDocumento(busca);
		// Um documento vazio combinaria com todos os hóspedes.
		if (documento.isEmpty()) {
			return hospedeRepository.findByNomeContainingIgnoreCase(busca, pageable);
		}
		return hospedeRepository.findByNomeContainingIgnoreCaseOrDocumentoContaining(busca, documento, pageable);
	}

	// Busca de um hóspede pelo id, lançando exceção se não encontrado.
	private Hospede buscarEntidade(Long id) {
		return hospedeRepository.findById(id)
				.orElseThrow(() -> new RecursoNaoEncontradoException("Hóspede não encontrado."));
	}

	// Valida se o documento do hóspede já está em uso, ignorando o hóspede atual (para permitir atualização sem conflito).
	private void validarDocumentoDisponivel(String documento, Long idAtual) {
		hospedeRepository.findByDocumento(Hospede.normalizarDocumento(documento))
				.filter(existente -> !existente.getId().equals(idAtual))
				.ifPresent(existente -> {
					throw new ConflitoException("Já existe um hóspede com este documento.");
				});
	}

}

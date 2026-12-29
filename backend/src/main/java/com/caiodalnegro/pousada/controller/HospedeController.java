package com.caiodalnegro.pousada.controller;

import java.net.URI;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.caiodalnegro.pousada.dto.HospedeRequest;
import com.caiodalnegro.pousada.dto.HospedeResponse;
import com.caiodalnegro.pousada.dto.PaginaResponse;
import com.caiodalnegro.pousada.service.HospedeService;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

/** Rotas dos hóspedes, abertas a toda a equipe e nunca ao público. */
@RestController
@RequestMapping("/api/hospedes")
public class HospedeController {

	// Serviço de hóspedes, para delegar regras de negócio.
	private final HospedeService hospedeService;

	// Construtor que injeta o serviço de hóspedes.
	public HospedeController(HospedeService hospedeService) {
		this.hospedeService = hospedeService;
	}

	// O limite de tamanho impede que uma única requisição carregue a tabela inteira.
	@GetMapping
	public PaginaResponse<HospedeResponse> listar(@RequestParam(defaultValue = "") String busca,
			@RequestParam(defaultValue = "0") @Min(0) int pagina,
			@RequestParam(defaultValue = "20") @Min(1) @Max(100) int tamanho) {
		return hospedeService.listar(busca, pagina, tamanho);
	}

	// Busca de um hóspede pelo id, retornando 404 se não encontrado.
	@GetMapping("/{id}")
	public HospedeResponse buscar(@PathVariable Long id) {
		return hospedeService.buscar(id);
	}

	// Criação de um novo hóspede, retornando 201 Created com o local do recurso criado.
	@PostMapping
	public ResponseEntity<HospedeResponse> criar(@Valid @RequestBody HospedeRequest request) {
		HospedeResponse criado = hospedeService.criar(request);
		return ResponseEntity.created(URI.create("/api/hospedes/" + criado.id())).body(criado);
	}

	// Atualização de um hóspede existente, retornando 200 OK com o recurso atualizado.
	@PutMapping("/{id}")
	public HospedeResponse atualizar(@PathVariable Long id, @Valid @RequestBody HospedeRequest request) {
		return hospedeService.atualizar(id, request);
	}

}

package com.caiodalnegro.pousada.controller;

import java.net.URI;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.caiodalnegro.pousada.dto.AcomodacaoRequest;
import com.caiodalnegro.pousada.dto.AcomodacaoResponse;
import com.caiodalnegro.pousada.service.AcomodacaoService;

import jakarta.validation.Valid;

/** Rotas das acomodações. As permissões de cada uma ficam em SegurancaConfig. */
@RestController
public class AcomodacaoController {

	private final AcomodacaoService acomodacaoService;

	public AcomodacaoController(AcomodacaoService acomodacaoService) {
		this.acomodacaoService = acomodacaoService;
	}

	@GetMapping("/api/acomodacoes")
	public List<AcomodacaoResponse> listarAtivas() {
		return acomodacaoService.listarAtivas();
	}

	@GetMapping("/api/acomodacoes/{id}")
	public AcomodacaoResponse buscarAtiva(@PathVariable Long id) {
		return acomodacaoService.buscarAtiva(id);
	}

	@GetMapping("/api/painel/acomodacoes")
	public List<AcomodacaoResponse> listarTodas() {
		return acomodacaoService.listarTodas();
	}

	// Responde 201 com o endereço do novo registro no cabeçalho Location.
	@PostMapping("/api/acomodacoes")
	public ResponseEntity<AcomodacaoResponse> criar(@Valid @RequestBody AcomodacaoRequest request) {
		AcomodacaoResponse criada = acomodacaoService.criar(request);
		return ResponseEntity.created(URI.create("/api/acomodacoes/" + criada.id())).body(criada);
	}

	@PutMapping("/api/acomodacoes/{id}")
	public AcomodacaoResponse atualizar(@PathVariable Long id, @Valid @RequestBody AcomodacaoRequest request) {
		return acomodacaoService.atualizar(id, request);
	}

	/** Desativa em vez de excluir, para preservar o histórico de reservas. */
	@DeleteMapping("/api/acomodacoes/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void desativar(@PathVariable Long id) {
		acomodacaoService.desativar(id);
	}

}

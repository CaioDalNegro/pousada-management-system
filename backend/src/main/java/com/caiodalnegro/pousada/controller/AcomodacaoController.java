package com.caiodalnegro.pousada.controller;

import java.net.URI;
import java.time.LocalDate;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.caiodalnegro.pousada.dto.AcomodacaoRequest;
import com.caiodalnegro.pousada.dto.AcomodacaoResponse;
import com.caiodalnegro.pousada.service.AcomodacaoService;
import com.caiodalnegro.pousada.service.ReservaService;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;

/** Rotas das acomodações. As permissões de cada uma ficam em SegurancaConfig. */
@RestController
public class AcomodacaoController {

	
	private final AcomodacaoService acomodacaoService; 	// Serviço de acomodações, para delegar regras de negócio.
	private final ReservaService reservaService;		// Serviço de reservas, para delegar regras de negócio.

	// Construtor que injeta os serviços de acomodações e reservas.
	public AcomodacaoController(AcomodacaoService acomodacaoService, ReservaService reservaService) {
		this.acomodacaoService = acomodacaoService;
		this.reservaService = reservaService;
	}

	// Listagem de acomodações ativas, para o público e para a equipe.
	@GetMapping("/api/acomodacoes")
	public List<AcomodacaoResponse> listarAtivas() {
		return acomodacaoService.listarAtivas();
	}

	// Busca de uma acomodação ativa pelo id, retornando 404 se não encontrada.
	@GetMapping("/api/acomodacoes/{id}")
	public AcomodacaoResponse buscarAtiva(@PathVariable Long id) {
		return acomodacaoService.buscarAtiva(id);
	}

	// Listagem de acomodações disponíveis para o período e número de hóspedes informados, para o público e para a equipe.
	@GetMapping("/api/acomodacoes/disponiveis")
	public List<AcomodacaoResponse> listarDisponiveis(
			@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate entrada,
			@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate saida,
			@RequestParam(defaultValue = "1") @Min(1) int hospedes) {
		return reservaService.listarDisponiveis(entrada, saida, hospedes);
	}

	// Listagem de todas as acomodações, incluindo as desativadas, para a equipe.
	@GetMapping("/api/painel/acomodacoes")
	public List<AcomodacaoResponse> listarTodas() {
		return acomodacaoService.listarTodas();
	}

	// Busca de uma acomodação pelo id, retornando 404 se não encontrada, para a equipe.
	@PostMapping("/api/acomodacoes")
	public ResponseEntity<AcomodacaoResponse> criar(@Valid @RequestBody AcomodacaoRequest request) {
		AcomodacaoResponse criada = acomodacaoService.criar(request);
		return ResponseEntity.created(URI.create("/api/acomodacoes/" + criada.id())).body(criada);
	}

	// Atualização de uma acomodação existente, retornando 200 OK com o recurso atualizado, para a equipe.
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

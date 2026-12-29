package com.caiodalnegro.pousada.controller;

import java.net.URI;
import java.time.LocalDate;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.caiodalnegro.pousada.dto.CancelamentoRequest;
import com.caiodalnegro.pousada.dto.PaginaResponse;
import com.caiodalnegro.pousada.dto.ReservaRequest;
import com.caiodalnegro.pousada.dto.ReservaResponse;
import com.caiodalnegro.pousada.entity.StatusReserva;
import com.caiodalnegro.pousada.service.ReservaService;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

/** Rotas das reservas, abertas a toda a equipe e nunca ao público. */
@RestController
@RequestMapping("/api/reservas")
public class ReservaController {

	// Serviço de reservas, para delegar regras de negócio.
	private final ReservaService reservaService;

	// Construtor que injeta o serviço de reservas.
	public ReservaController(ReservaService reservaService) {
		this.reservaService = reservaService;
	}

	// Listagem paginada de reservas, com filtros opcionais por status e datas.
	@GetMapping
	public PaginaResponse<ReservaResponse> listar(@RequestParam(required = false) StatusReserva status,
			@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate de,
			@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate ate,
			@RequestParam(defaultValue = "0") @Min(0) int pagina,
			@RequestParam(defaultValue = "20") @Min(1) @Max(100) int tamanho) {
		return reservaService.listar(status, de, ate, pagina, tamanho);
	}

	// Busca de uma reserva pelo id, retornando 404 se não encontrado.
	@GetMapping("/{id}")
	public ReservaResponse buscar(@PathVariable Long id) {
		return reservaService.buscar(id);
	}

	// Criação de uma nova reserva, retornando 201 Created com o local do recurso criado.
	@PostMapping
	public ResponseEntity<ReservaResponse> criar(@Valid @RequestBody ReservaRequest request,
			@AuthenticationPrincipal Jwt jwt) {
		ReservaResponse criada = reservaService.criar(request, Long.valueOf(jwt.getSubject()));
		return ResponseEntity.created(URI.create("/api/reservas/" + criada.id())).body(criada);
	}

	// Check-in, check-out e cancelamento de reservas, retornando 200 OK com o recurso atualizado.
	@PostMapping("/{id}/checkin")
	public ReservaResponse fazerCheckin(@PathVariable Long id) {
		return reservaService.fazerCheckin(id);
	}

	// Check-out e cancelamento de reservas, retornando 200 OK com o recurso atualizado.
	@PostMapping("/{id}/checkout")
	public ReservaResponse fazerCheckout(@PathVariable Long id) {
		return reservaService.fazerCheckout(id);
	}

	// Cancelamento de reservas, retornando 200 OK com o recurso atualizado.
	@PostMapping("/{id}/cancelamento")
	public ReservaResponse cancelar(@PathVariable Long id, @Valid @RequestBody CancelamentoRequest request) {
		return reservaService.cancelar(id, request.motivo());
	}
}

package com.caiodalnegro.pousada.controller;

import java.net.URI;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.caiodalnegro.pousada.dto.FuncionarioCriacaoRequest;
import com.caiodalnegro.pousada.dto.FuncionarioEdicaoRequest;
import com.caiodalnegro.pousada.dto.FuncionarioResponse;
import com.caiodalnegro.pousada.dto.RedefinicaoSenhaRequest;
import com.caiodalnegro.pousada.service.FuncionarioService;

import jakarta.validation.Valid;

/** Gestão das contas da equipe, restrita ao administrador em SegurancaConfig. */
@RestController
@RequestMapping("/api/funcionarios")
public class FuncionarioController {

	private final FuncionarioService funcionarioService;

	public FuncionarioController(FuncionarioService funcionarioService) {
		this.funcionarioService = funcionarioService;
	}

	@GetMapping
	public List<FuncionarioResponse> listar() {
		return funcionarioService.listar();
	}

	@GetMapping("/{id}")
	public FuncionarioResponse buscar(@PathVariable Long id) {
		return funcionarioService.buscar(id);
	}

	@PostMapping
	public ResponseEntity<FuncionarioResponse> criar(@Valid @RequestBody FuncionarioCriacaoRequest request) {
		FuncionarioResponse criado = funcionarioService.criar(request);
		return ResponseEntity.created(URI.create("/api/funcionarios/" + criado.id())).body(criado);
	}

	@PutMapping("/{id}")
	public FuncionarioResponse atualizar(@PathVariable Long id,
			@Valid @RequestBody FuncionarioEdicaoRequest request) {
		return funcionarioService.atualizar(id, request);
	}

	@PostMapping("/{id}/desativacao")
	public FuncionarioResponse desativar(@PathVariable Long id) {
		return funcionarioService.desativar(id);
	}

	@PostMapping("/{id}/ativacao")
	public FuncionarioResponse ativar(@PathVariable Long id) {
		return funcionarioService.ativar(id);
	}

	@PutMapping("/{id}/senha")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void redefinirSenha(@PathVariable Long id, @Valid @RequestBody RedefinicaoSenhaRequest request) {
		funcionarioService.redefinirSenha(id, request.novaSenha());
	}

}

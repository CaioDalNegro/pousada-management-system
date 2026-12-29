package com.caiodalnegro.pousada.service;

import java.nio.charset.StandardCharsets;
import java.util.List;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.caiodalnegro.pousada.dto.FuncionarioCriacaoRequest;
import com.caiodalnegro.pousada.dto.FuncionarioEdicaoRequest;
import com.caiodalnegro.pousada.dto.FuncionarioResponse;
import com.caiodalnegro.pousada.dto.TrocaSenhaRequest;
import com.caiodalnegro.pousada.entity.Funcionario;
import com.caiodalnegro.pousada.entity.Perfil;
import com.caiodalnegro.pousada.exception.ConflitoException;
import com.caiodalnegro.pousada.exception.DadosInvalidosException;
import com.caiodalnegro.pousada.exception.RecursoNaoEncontradoException;
import com.caiodalnegro.pousada.repository.FuncionarioRepository;

/** Regras das contas da equipe. */
@Service
public class FuncionarioService {

	// Limite do BCrypt é 72 bytes, e não caracteres. Letras acentuadas ocupam mais de um byte.
	private static final int LIMITE_BCRYPT_BYTES = 72;

	private final FuncionarioRepository funcionarioRepository; 	// Repositório de funcionários, para persistência e consulta.
	private final PasswordEncoder passwordEncoder;				// Codificador de senhas, para armazenar apenas hashes.
	private final SessaoService sessaoService;					// Sessões abertas, para desconectar o funcionário.
	private final LimiteLoginService limiteLoginService;		// Tentativas de login, para liberar quem foi bloqueado.

	// Construtor que injeta o repositório de funcionários e o codificador de senhas.
	public FuncionarioService(FuncionarioRepository funcionarioRepository, PasswordEncoder passwordEncoder,
			SessaoService sessaoService, LimiteLoginService limiteLoginService) {
		this.funcionarioRepository = funcionarioRepository;
		this.passwordEncoder = passwordEncoder;
		this.sessaoService = sessaoService;
		this.limiteLoginService = limiteLoginService;
	}

	/** Inclui as contas desativadas, para que possam ser reativadas. */
	public List<FuncionarioResponse> listar() {
		return funcionarioRepository.findAllByOrderByNomeAscIdAsc().stream()
				.map(FuncionarioResponse::de)
				.toList();
	}

	// Busca de um funcionário pelo id, lançando exceção se não encontrado.
	public FuncionarioResponse buscar(Long id) {
		return FuncionarioResponse.de(buscarEntidade(id));
	}

	// Criação de um novo funcionário, validando que o e-mail não esteja em uso.
	@Transactional
	public FuncionarioResponse criar(FuncionarioCriacaoRequest request) {
		validarEmailDisponivel(request.email(), null);
		return FuncionarioResponse.de(funcionarioRepository.save(new Funcionario(request.nome(), request.email(),
				gerarHash(request.senha()), request.perfil())));
	}

	// Atualização de um funcionário existente, validando que o e-mail não esteja em uso por outro funcionário.
	@Transactional
	public FuncionarioResponse atualizar(Long id, FuncionarioEdicaoRequest request) {
		List<Funcionario> administradores = bloquearAdministradores();
		Funcionario funcionario = buscarEntidade(id);
		validarEmailDisponivel(request.email(), id);
		if (request.perfil() != Perfil.ADMIN) {
			exigirOutroAdministrador(funcionario, administradores);
		}
		funcionario.atualizar(request.nome(), request.email(), request.perfil());
		return FuncionarioResponse.de(funcionario);
	}

	// Exclusão de um funcionário existente, garantindo que sempre haja pelo menos um administrador ativo.
	@Transactional
	public FuncionarioResponse desativar(Long id) {
		List<Funcionario> administradores = bloquearAdministradores();
		Funcionario funcionario = buscarEntidade(id);
		exigirOutroAdministrador(funcionario, administradores);
		funcionario.desativar();
		sessaoService.encerrarTodas(id);
		return FuncionarioResponse.de(funcionario);
	}

	// Reativação de um funcionário existente, garantindo que sempre haja pelo menos um administrador ativo.
	@Transactional
	public FuncionarioResponse ativar(Long id) {
		Funcionario funcionario = buscarEntidade(id);
		funcionario.ativar();
		return FuncionarioResponse.de(funcionario);
	}

	// Redefinição de senha de um funcionário existente, sem exigir a senha atual. Usado apenas por administradores.
	@Transactional
	public void redefinirSenha(Long id, String novaSenha) {
		Funcionario funcionario = buscarEntidade(id);
		funcionario.alterarSenha(gerarHash(novaSenha));
		sessaoService.encerrarTodas(id);
		limiteLoginService.liberar(funcionario.getEmail());
	}

	// Redefinição de senha do próprio funcionário, exigindo a senha atual. Usado apenas pelo próprio funcionário.
	@Transactional
	public void trocarPropriaSenha(Long id, TrocaSenhaRequest request, String sessaoAtual) {
		Funcionario funcionario = buscarEntidade(id);
		if (!passwordEncoder.matches(request.senhaAtual(), funcionario.getSenhaHash())) {
			throw new DadosInvalidosException("A senha atual está incorreta.");
		}
		funcionario.alterarSenha(gerarHash(request.novaSenha()));
		// Desconecta os outros navegadores, para o caso de a senha antiga ter vazado.
		sessaoService.encerrarOutras(id, sessaoAtual);
	}

	// Bloqueia os administradores ativos, para que não possam ser desativados ou excluídos.
	private List<Funcionario> bloquearAdministradores() {
		return funcionarioRepository.findWithLockByPerfilAndAtivoTrueOrderById(Perfil.ADMIN);
	}

	// Garante que sempre haja pelo menos um administrador ativo, mesmo que o funcionário atual seja desativado ou excluído.
	private void exigirOutroAdministrador(Funcionario funcionario, List<Funcionario> administradores) {
		boolean unico = administradores.size() == 1
				&& administradores.getFirst().getId().equals(funcionario.getId());
		if (unico) {
			throw new ConflitoException("O sistema precisa de ao menos um administrador ativo.");
		}
	}

	// Gera o hash da senha, validando que não ultrapasse o limite do BCrypt.
	private String gerarHash(String senha) {
		// O limite do BCrypt é em bytes, e letras acentuadas ocupam mais de um.
		if (senha.getBytes(StandardCharsets.UTF_8).length > LIMITE_BCRYPT_BYTES) {
			throw new DadosInvalidosException("A senha é longa demais. Use menos caracteres ou evite acentos.");
		}
		return passwordEncoder.encode(senha);
	}

	// Busca de um funcionário pelo id, lançando exceção se não encontrado.
	private Funcionario buscarEntidade(Long id) {
		return funcionarioRepository.findById(id)
				.orElseThrow(() -> new RecursoNaoEncontradoException("Funcionário não encontrado."));
	}

	// Valida se o e-mail está disponível para uso, excluindo o funcionário atual.
	private void validarEmailDisponivel(String email, Long idAtual) {
		funcionarioRepository.findByEmail(Funcionario.normalizarEmail(email))
				.filter(existente -> !existente.getId().equals(idAtual))
				.ifPresent(existente -> {
					throw new ConflitoException("Já existe um funcionário com este e-mail.");
				});
	}

}

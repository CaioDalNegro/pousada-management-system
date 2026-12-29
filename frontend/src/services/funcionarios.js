import { chamarComSessao } from './sessao.js'

/** Todas as contas, inclusive as desativadas. */
export function listarFuncionarios(signal) {
  return chamarComSessao('/funcionarios', { signal })
}

export function buscarFuncionario(id, signal) {
  return chamarComSessao(`/funcionarios/${id}`, { signal })
}

export function criarFuncionario(dados) {
  return chamarComSessao('/funcionarios', { metodo: 'POST', corpo: dados })
}

/** Altera nome, e-mail e perfil. A senha e o acesso têm funções próprias. */
export function atualizarFuncionario(id, dados) {
  return chamarComSessao(`/funcionarios/${id}`, { metodo: 'PUT', corpo: dados })
}

/** Define uma nova senha para outra pessoa e a desconecta. */
export function redefinirSenha(id, novaSenha) {
  return chamarComSessao(`/funcionarios/${id}/senha`, { metodo: 'PUT', corpo: { novaSenha } })
}

export function desativarFuncionario(id) {
  return chamarComSessao(`/funcionarios/${id}/desativacao`, { metodo: 'POST' })
}

export function ativarFuncionario(id) {
  return chamarComSessao(`/funcionarios/${id}/ativacao`, { metodo: 'POST' })
}

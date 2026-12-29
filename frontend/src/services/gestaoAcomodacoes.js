import { chamarComSessao } from './sessao.js'

/*
 * Rotas da equipe. Ficam separadas de acomodacoes.js para que o site público não carregue
 * o código da sessão.
 */

/** Inclui as que estão em manutenção ou inativas. */
export function listarTodas(signal) {
  return chamarComSessao('/painel/acomodacoes', { signal })
}

export function criarAcomodacao(dados) {
  return chamarComSessao('/acomodacoes', { metodo: 'POST', corpo: dados })
}

export function atualizarAcomodacao(id, dados) {
  return chamarComSessao(`/acomodacoes/${id}`, { metodo: 'PUT', corpo: dados })
}

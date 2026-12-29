import { chamarComSessao } from './sessao.js'

/** @param filtros busca por nome ou documento, e pagina, que na API começa em 0 */
export function listarHospedes({ busca, pagina }, signal) {
  return chamarComSessao('/hospedes', { parametros: { busca, pagina }, signal })
}

export function buscarHospede(id, signal) {
  return chamarComSessao(`/hospedes/${id}`, { signal })
}

export function criarHospede(dados) {
  return chamarComSessao('/hospedes', { metodo: 'POST', corpo: dados })
}

export function atualizarHospede(id, dados) {
  return chamarComSessao(`/hospedes/${id}`, { metodo: 'PUT', corpo: dados })
}

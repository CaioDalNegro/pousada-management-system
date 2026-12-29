import { chamarApi } from './api.js'

/** Acomodações visíveis ao público. */
export function listarAcomodacoes(signal) {
  return chamarApi('/acomodacoes', { signal })
}

/** Acomodações livres no período e que comportam os hóspedes. */
export function listarDisponiveis({ entrada, saida, hospedes }, signal) {
  return chamarApi('/acomodacoes/disponiveis', { parametros: { entrada, saida, hospedes }, signal })
}

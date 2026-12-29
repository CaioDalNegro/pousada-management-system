import { chamarComSessao } from './sessao.js'

/** @param filtros status, de, ate, pagina (na API começa em 0) e tamanho, todos opcionais */
export function listarReservas(filtros, signal) {
  return chamarComSessao('/reservas', { parametros: filtros, signal })
}

export function buscarReserva(id, signal) {
  return chamarComSessao(`/reservas/${id}`, { signal })
}

export function criarReserva(dados) {
  return chamarComSessao('/reservas', { metodo: 'POST', corpo: dados })
}

export function fazerCheckin(id) {
  return chamarComSessao(`/reservas/${id}/checkin`, { metodo: 'POST' })
}

export function fazerCheckout(id) {
  return chamarComSessao(`/reservas/${id}/checkout`, { metodo: 'POST' })
}

export function cancelarReserva(id, motivo) {
  return chamarComSessao(`/reservas/${id}/cancelamento`, { metodo: 'POST', corpo: { motivo } })
}

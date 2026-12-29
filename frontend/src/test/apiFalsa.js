import { vi } from 'vitest'

/** Token com o formato de um JWT, mas sem assinatura. */
export function criarToken(funcionarioId, versao = 1) {
  return `x.${btoa(JSON.stringify({ sub: String(funcionarioId), versao }))}.x`
}

/**
 * Substitui o fetch por respostas programadas.
 *
 * @param {Record<string, (requisicao: { corpo: any, token?: string }) => [number, any?] | Promise<[number, any?]>>} rotas
 *   chave no formato "POST /auth/login"; o valor devolve [status, corpo]. A falta da rota é um erro 404.
 */
export function simularApi(rotas) {
  const fetchFalso = vi.fn(async (url, { method, headers, body }) => {
    const responder = rotas[`${method} ${url.replace(/^\/api/, '')}`] ?? (() => [404])
    const [status, corpo] = await responder({
      corpo: body && JSON.parse(body),
      token: headers.Authorization?.replace('Bearer ', ''),
    })
    return new Response(corpo === undefined ? null : JSON.stringify(corpo), { status })
  })
  vi.stubGlobal('fetch', fetchFalso)
  return {
    contar: (rota) =>
      fetchFalso.mock.calls.filter(([url, { method }]) => `${method} ${url.replace(/^\/api/, '')}` === rota).length,
  }
}

import { expect, test, vi } from 'vitest'

import { chamarApi } from './api.js'

function simularResposta(corpo, status) {
  const fetchFalso = vi.fn().mockResolvedValue(new Response(corpo, { status }))
  vi.stubGlobal('fetch', fetchFalso)
  return fetchFalso
}

test('envia os parâmetros preenchidos e devolve o JSON', async () => {
  const fetchFalso = simularResposta('[{"id":1}]', 200)

  const dados = await chamarApi('/hospedes', { parametros: { busca: 'Zé & Cia', pagina: 0, status: '' } })

  expect(dados).toEqual([{ id: 1 }])
  expect(fetchFalso.mock.calls[0][0]).toBe('/api/hospedes?busca=Z%C3%A9+%26+Cia&pagina=0')
})

test('envia o corpo como JSON e aceita resposta sem conteúdo', async () => {
  const fetchFalso = simularResposta(null, 204)

  await expect(chamarApi('/auth/senha', { metodo: 'PUT', corpo: { a: 1 } })).resolves.toBeNull()
  expect(fetchFalso.mock.calls[0][1]).toMatchObject({
    method: 'PUT',
    body: '{"a":1}',
    headers: { 'Content-Type': 'application/json' },
  })
})

test('repassa a mensagem e os campos inválidos informados pela API', async () => {
  simularResposta('{"detail":"Há campos inválidos.","erros":{"nome":"Informe o nome"}}', 400)

  await expect(chamarApi('/hospedes')).rejects.toMatchObject({
    message: 'Há campos inválidos.',
    status: 400,
    campos: { nome: 'Informe o nome' },
  })
})

test('usa uma mensagem genérica quando o erro não vem da API', async () => {
  simularResposta('<html>Bad Gateway</html>', 502)

  await expect(chamarApi('/hospedes')).rejects.toMatchObject({
    message: expect.stringContaining('Tente novamente'),
    status: 502,
  })
})

test('informa a falta de conexão', async () => {
  vi.stubGlobal('fetch', vi.fn().mockRejectedValue(new TypeError('Failed to fetch')))

  await expect(chamarApi('/hospedes')).rejects.toMatchObject({
    message: expect.stringContaining('Sem conexão'),
    status: 0,
  })
})

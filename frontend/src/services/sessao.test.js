import { beforeEach, expect, test, vi } from 'vitest'

import { criarToken, simularApi } from '../test/apiFalsa.js'

const RENOVACAO = 'POST /auth/renovacao'
const VELHO = criarToken(1, 1)
const NOVO = criarToken(1, 2)

// O token fica na memória do módulo, então cada teste usa uma cópia nova dele.
let sessao

beforeEach(async () => {
  vi.resetModules()
  sessao = await import('./sessao.js')
})

/** Entra com VELHO, que a API recusa em /reservas como se tivesse expirado. */
async function entrarComTokenQueExpira(renovacao) {
  const api = simularApi({
    'POST /auth/login': () => [200, { token: VELHO }],
    'GET /auth/me': () => [200, { id: 1 }],
    'POST /reservas': ({ token, corpo }) => (token === NOVO ? [201, corpo] : [401]),
    'GET /hospedes': ({ token }) => (token === NOVO ? [200, []] : [401]),
    [RENOVACAO]: renovacao,
  })
  await sessao.entrar('ana@teste.com', 'senha')
  return api
}

test('sem token na memória, renova antes de chamar', async () => {
  const api = simularApi({
    [RENOVACAO]: () => [200, { token: NOVO }],
    'GET /auth/me': ({ token }) => (token === NOVO ? [200, { nome: 'Ana' }] : [401]),
  })

  expect(await sessao.buscarFuncionario()).toEqual({ nome: 'Ana' })
  expect(api.contar('GET /auth/me')).toBe(1)
})

test('sem sessão, não há funcionário; sem conexão, há um erro', async () => {
  simularApi({ [RENOVACAO]: () => [401] })
  expect(await sessao.buscarFuncionario()).toBeNull()

  simularApi({ [RENOVACAO]: () => [500] })
  await expect(sessao.buscarFuncionario()).rejects.toMatchObject({ status: 500 })
})

test('token expirado é renovado e a chamada se repete com os mesmos dados', async () => {
  await entrarComTokenQueExpira(() => [200, { token: NOVO }])

  await expect(sessao.chamarComSessao('/reservas', { metodo: 'POST', corpo: { a: 1 } })).resolves.toEqual({ a: 1 })
})

test('chamadas simultâneas fazem uma única renovação', async () => {
  const api = await entrarComTokenQueExpira(() => [200, { token: NOVO }])

  await Promise.all([
    sessao.chamarComSessao('/hospedes'),
    sessao.chamarComSessao('/hospedes'),
    sessao.chamarComSessao('/reservas', { metodo: 'POST', corpo: {} }),
  ])
  expect(api.contar(RENOVACAO)).toBe(1)
})

test('avisa quando a sessão termina, mas não quando a conexão falha', async () => {
  let resposta = [500]
  await entrarComTokenQueExpira(() => resposta)
  const avisar = vi.fn()
  sessao.aoExpirar(avisar)

  await expect(sessao.chamarComSessao('/hospedes')).rejects.toMatchObject({ status: 500 })
  expect(avisar).not.toHaveBeenCalled()

  resposta = [401]
  await expect(sessao.chamarComSessao('/hospedes')).rejects.toMatchObject({ status: 401 })
  expect(avisar).toHaveBeenCalledOnce()
})

test('não assume a sessão de outra pessoa que entrou em outra aba', async () => {
  await entrarComTokenQueExpira(() => [200, { token: criarToken(2) }])
  const avisar = vi.fn()
  sessao.aoExpirar(avisar)

  await expect(sessao.chamarComSessao('/hospedes')).rejects.toMatchObject({ status: 401 })
  expect(avisar).toHaveBeenCalledOnce()
})

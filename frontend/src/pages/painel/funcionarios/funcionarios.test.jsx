import { fireEvent, render, screen, waitFor, within } from '@testing-library/react'
import { createMemoryRouter, RouterProvider } from 'react-router'
import { afterEach, beforeEach, expect, test, vi } from 'vitest'

import { criarToken, simularApi } from '../../../test/apiFalsa.js'

const BIA = { id: 1, nome: 'Bia Admin', email: 'bia@teste.com', perfil: 'ADMIN', ativo: true }
const ANA = { id: 2, nome: 'Ana Lima', email: 'ana@teste.com', perfil: 'RECEPCIONISTA', ativo: true }

let ana
let recusa
let recebido
let api

beforeEach(() => {
  ana = { ...ANA }
  recusa = null
  recebido = null
  const receber = (responder) => ({ corpo }) => {
    recebido = corpo
    return recusa ?? responder(corpo)
  }
  api = simularApi({
    'POST /auth/renovacao': () => [200, { token: criarToken(BIA.id) }],
    'GET /auth/me': () => [200, BIA],
    'PUT /auth/senha': receber(() => [204]),
    'GET /funcionarios': () => [200, [ana, BIA, { ...ANA, id: 3, nome: 'Caio', ativo: false }]],
    'GET /funcionarios/1': () => [200, BIA],
    'GET /funcionarios/2': () => [200, ana],
    'POST /funcionarios': receber(({ nome }) => [201, { ...ANA, id: 4, nome }]),
    'PUT /funcionarios/1': receber((corpo) => [200, { ...BIA, ...corpo }]),
    'PUT /funcionarios/2': receber((corpo) => [200, { ...ana, ...corpo }]),
    'PUT /funcionarios/2/senha': receber(() => [204]),
    'POST /funcionarios/2/desativacao': () => recusa ?? [200, { ...ana, ativo: false }],
    'POST /funcionarios/2/ativacao': () => recusa ?? [200, { ...ana, ativo: true }],
  })
})

afterEach(() => vi.restoreAllMocks())

async function abrir(endereco) {
  // Descarta o token guardado pelo teste anterior.
  vi.resetModules()
  const { rotas } = await import('../../../rotas.jsx')
  const router = createMemoryRouter(rotas, { initialEntries: [endereco] })
  render(<RouterProvider router={router} />)
  return router
}

async function preencher(rotulo, valor) {
  fireEvent.change(await screen.findByLabelText(rotulo), { target: { value: valor } })
}

async function clicar(nome) {
  fireEvent.click(await screen.findByRole('button', { name: nome }))
}

test('a lista mostra o perfil e quem está desativado', async () => {
  await abrir('/painel/funcionarios')

  const linhaDe = (nome) => within(screen.getByRole('link', { name: nome }).closest('tr'))
  await screen.findByRole('link', { name: 'Ana Lima' })
  expect(linhaDe('Ana Lima').getByText('Recepção')).toBeInTheDocument()
  expect(linhaDe('Ana Lima').getByText('Ativo')).toBeInTheDocument()
  expect(linhaDe('Bia Admin').getByText('Administrador')).toBeInTheDocument()
  expect(linhaDe('Caio').getByText('Desativado')).toBeInTheDocument()
})

test('cadastra com a senha inicial, por padrão na recepção', async () => {
  const router = await abrir('/painel/funcionarios/novo')
  await preencher('Nome completo', 'Davi Reis')
  await preencher('E-mail', 'davi@teste.com')
  await preencher('Senha inicial', 'inicial-123')
  await clicar('Salvar')

  expect(await screen.findByText('Davi Reis: dados salvos.')).toBeInTheDocument()
  expect(router.state.location.pathname).toBe('/painel/funcionarios')
  expect(recebido).toEqual({
    nome: 'Davi Reis',
    email: 'davi@teste.com',
    perfil: 'RECEPCIONISTA',
    senha: 'inicial-123',
  })
})

test('mostra a recusa de um e-mail já usado e mantém o que foi digitado', async () => {
  recusa = [409, { detail: 'Já existe um funcionário com este e-mail.' }]
  await abrir('/painel/funcionarios/2')
  await preencher('E-mail', 'bia@teste.com')
  await clicar('Salvar')

  expect(await screen.findByRole('alert')).toHaveTextContent('Já existe um funcionário')
  expect(screen.getByLabelText('E-mail')).toHaveValue('bia@teste.com')
})

test('edita outra pessoa sem enviar senha', async () => {
  await abrir('/painel/funcionarios/2')
  await preencher('Perfil', 'ADMIN')
  await clicar('Salvar')

  expect(await screen.findByText('Ana Lima: dados salvos.')).toBeInTheDocument()
  expect(recebido).toEqual({ nome: 'Ana Lima', email: 'ana@teste.com', perfil: 'ADMIN' })
})

test('na própria conta, não permite mudar o perfil nem perder o acesso', async () => {
  await abrir('/painel/funcionarios/1')

  expect(await screen.findByLabelText('Perfil')).toBeDisabled()
  expect(screen.getByText(/Esta é a sua conta/)).toBeInTheDocument()
  expect(screen.queryByRole('button', { name: 'Desativar acesso' })).not.toBeInTheDocument()
  expect(screen.queryByRole('button', { name: 'Redefinir senha' })).not.toBeInTheDocument()

  await preencher('Nome completo', 'Beatriz Admin')
  await clicar('Salvar')
  await screen.findByText('Beatriz Admin: dados salvos.')
  expect(recebido.perfil).toBe('ADMIN')
  // O menu acompanha a mudança.
  expect(within(screen.getByRole('banner')).getByText('Beatriz Admin')).toBeInTheDocument()
})

test('redefine a senha de outra pessoa', async () => {
  await abrir('/painel/funcionarios/2')
  await preencher('Nova senha', 'provisoria-1')
  await clicar('Redefinir senha')

  expect(await screen.findByText(/A senha anterior de Ana Lima não funciona mais/)).toBeInTheDocument()
  expect(recebido).toEqual({ novaSenha: 'provisoria-1' })
  expect(screen.queryByLabelText('Nova senha')).not.toBeInTheDocument()
})

test('desativa e reativa, mantendo o que estava sendo editado', async () => {
  vi.spyOn(window, 'confirm').mockReturnValue(true)
  await abrir('/painel/funcionarios/2')
  await preencher('Nome completo', 'Ana L.')
  await clicar('Desativar acesso')

  expect(await screen.findByText(/^Desativado\./)).toBeInTheDocument()
  expect(screen.getByLabelText('Nome completo')).toHaveValue('Ana L.')

  await clicar('Reativar acesso')
  expect(await screen.findByText(/^Ativo\./)).toBeInTheDocument()
})

test('não desativa sem confirmação', async () => {
  vi.spyOn(window, 'confirm').mockReturnValue(false)
  await abrir('/painel/funcionarios/2')
  await clicar('Desativar acesso')

  expect(window.confirm).toHaveBeenCalledWith('Desativar o acesso de Ana Lima?')
  expect(api.contar('POST /funcionarios/2/desativacao')).toBe(0)
})

test('mostra quando a API recusa a desativação', async () => {
  vi.spyOn(window, 'confirm').mockReturnValue(true)
  recusa = [409, { detail: 'O sistema precisa de ao menos um administrador ativo.' }]
  await abrir('/painel/funcionarios/2')
  await clicar('Desativar acesso')

  expect(await screen.findByRole('alert')).toHaveTextContent('ao menos um administrador')
  expect(screen.getByRole('button', { name: 'Desativar acesso' })).toBeEnabled()
})

async function preencherTroca(atual, nova, confirmacao) {
  await preencher('Senha atual', atual)
  await preencher('Nova senha', nova)
  await preencher('Repita a nova senha', confirmacao)
  await clicar('Alterar senha')
}

test('altera a própria senha', async () => {
  await abrir('/painel/senha')
  await preencherTroca('antiga-123', 'nova-12345', 'nova-12345')

  expect(await screen.findByText(/Senha alterada/)).toBeInTheDocument()
  expect(recebido).toEqual({ senhaAtual: 'antiga-123', novaSenha: 'nova-12345' })
})

test('não envia a troca se a repetição for diferente', async () => {
  await abrir('/painel/senha')
  await preencherTroca('antiga-123', 'nova-12345', 'nova-54321')

  await waitFor(() => expect(screen.getByLabelText('Repita a nova senha')).toBeInvalid())
  expect(api.contar('PUT /auth/senha')).toBe(0)
})

test('mostra quando a senha atual está incorreta', async () => {
  recusa = [400, { detail: 'A senha atual está incorreta.' }]
  await abrir('/painel/senha')
  await preencherTroca('errada-123', 'nova-12345', 'nova-12345')

  expect(await screen.findByRole('alert')).toHaveTextContent('A senha atual está incorreta.')
})

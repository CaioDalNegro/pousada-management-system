import { fireEvent, render, screen } from '@testing-library/react'
import { createMemoryRouter, RouterProvider } from 'react-router'
import { expect, test, vi } from 'vitest'

import { criarToken, simularApi } from '../../test/apiFalsa.js'
import { hoje } from '../../utils/datas.js'

const ANA = { id: 1, nome: 'Ana Lima', email: 'ana@teste.com', perfil: 'RECEPCIONISTA', ativo: true }

/** API com a sessão aberta, ou fechada se funcionario for null. */
function apiCom(funcionario, outrasRotas) {
  let conectado = funcionario
  const semReservas = () => [200, { itens: [], totalItens: 0, totalPaginas: 0 }]
  return simularApi({
    'POST /auth/renovacao': () => (conectado ? [200, { token: criarToken(conectado.id) }] : [401]),
    'GET /auth/me': () => [200, conectado],
    'POST /auth/login': ({ corpo }) => {
      if (corpo.senha !== 'certa') {
        return [401, { detail: 'E-mail ou senha inválidos.' }]
      }
      conectado = ANA
      return [200, { token: criarToken(ANA.id) }]
    },
    'POST /auth/logout': () => {
      conectado = null
      return [204]
    },
    [`GET /reservas?status=CONFIRMADA&ate=${hoje()}&tamanho=100`]: semReservas,
    [`GET /reservas?status=HOSPEDADA&ate=${hoje()}&tamanho=100`]: semReservas,
    ...outrasRotas,
  })
}

async function abrir(endereco) {
  // Descarta o token guardado pelo teste anterior.
  vi.resetModules()
  const { rotas } = await import('../../rotas.jsx')
  const router = createMemoryRouter(rotas, { initialEntries: [endereco] })
  render(<RouterProvider router={router} />)
  return router
}

async function preencherLogin(senha) {
  fireEvent.change(await screen.findByLabelText('E-mail'), { target: { value: ANA.email } })
  fireEvent.change(screen.getByLabelText('Senha'), { target: { value: senha } })
  fireEvent.click(screen.getByRole('button', { name: 'Entrar' }))
}

test('sem login, pede a entrada e depois volta à página desejada', async () => {
  apiCom(null)
  const router = await abrir('/painel/reservas?status=CONFIRMADA')

  await preencherLogin('certa')

  expect(await screen.findByRole('heading', { name: 'Reservas' })).toBeInTheDocument()
  expect(router.state.location.search).toBe('?status=CONFIRMADA')
})

test('senha errada mostra a mensagem da API e permite tentar de novo', async () => {
  apiCom(null)
  await abrir('/painel')
  await preencherLogin('errada')

  expect(await screen.findByRole('alert')).toHaveTextContent('E-mail ou senha inválidos.')
  expect(screen.getByLabelText('Senha')).toHaveValue('')

  await preencherLogin('certa')
  expect(await screen.findByRole('heading', { name: 'Olá, Ana' })).toBeInTheDocument()
})

test('com a sessão aberta, a tela de entrada leva ao painel', async () => {
  apiCom(ANA)
  await abrir('/painel/entrar')

  expect(await screen.findByRole('heading', { name: 'Olá, Ana' })).toBeInTheDocument()
})

test('a recepção não vê nem abre as páginas do administrador', async () => {
  apiCom(ANA)
  await abrir('/painel/funcionarios')

  expect(await screen.findByRole('heading', { name: 'Acesso restrito' })).toBeInTheDocument()
  expect(screen.getByRole('link', { name: 'Reservas' })).toBeInTheDocument()
  expect(screen.queryByRole('link', { name: 'Funcionários' })).not.toBeInTheDocument()
})

test('o administrador vê o menu completo', async () => {
  apiCom({ ...ANA, perfil: 'ADMIN' }, { 'GET /funcionarios': () => [200, []] })
  await abrir('/painel/funcionarios')

  expect(await screen.findByRole('heading', { name: 'Funcionários' })).toBeInTheDocument()
  expect(screen.getByRole('link', { name: 'Funcionários' })).toHaveAttribute('aria-current', 'page')
  expect(screen.getByRole('link', { name: 'Início' })).not.toHaveAttribute('aria-current')
})

test('sair volta à tela de entrada', async () => {
  const api = apiCom(ANA)
  await abrir('/painel')
  fireEvent.click(await screen.findByRole('button', { name: 'Sair' }))

  expect(await screen.findByRole('heading', { name: 'Entrar' })).toBeInTheDocument()
  expect(api.contar('POST /auth/logout')).toBe(1)
})

test('se não for possível sair, avisa que a sessão continua aberta', async () => {
  apiCom(ANA, { 'POST /auth/logout': () => [500] })
  await abrir('/painel')
  fireEvent.click(await screen.findByRole('button', { name: 'Sair' }))

  expect(await screen.findByRole('alert')).toHaveTextContent('Você ainda está conectado')
})

test('uma falha ao verificar a sessão não é tratada como falta de login', async () => {
  let fora = true
  apiCom(ANA, {
    'POST /auth/renovacao': () => (fora ? [502] : [200, { token: criarToken(ANA.id) }]),
  })
  await abrir('/painel')

  fora = await screen.findByRole('alert').then(() => false)
  fireEvent.click(screen.getByRole('button', { name: 'Tentar novamente' }))
  expect(await screen.findByRole('heading', { name: 'Olá, Ana' })).toBeInTheDocument()
})

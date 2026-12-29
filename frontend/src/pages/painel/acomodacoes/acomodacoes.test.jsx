import { fireEvent, render, screen, within } from '@testing-library/react'
import { createMemoryRouter, RouterProvider } from 'react-router'
import { beforeEach, expect, test, vi } from 'vitest'

import { criarToken, simularApi } from '../../../test/apiFalsa.js'

const ADMIN = { id: 1, nome: 'Bia', perfil: 'ADMIN' }

let acomodacoes
let respostaAoSalvar
let recebido

beforeEach(() => {
  acomodacoes = [
    {
      id: 7,
      nome: 'Chalé',
      descricao: 'Vista para o vale',
      fotoUrl: null,
      capacidade: 2,
      valorDiaria: 490.5,
      horarioCheckin: '14:00:00',
      horarioCheckout: '10:00:00',
      situacao: 'MANUTENCAO',
    },
  ]
  respostaAoSalvar = null
  recebido = null
  const salvar = ({ corpo }) => {
    recebido = corpo
    return respostaAoSalvar ?? [200, { id: 7, ...corpo }]
  }
  simularApi({
    'POST /auth/renovacao': () => [200, { token: criarToken(1) }],
    'GET /auth/me': () => [200, ADMIN],
    'GET /painel/acomodacoes': () => [200, acomodacoes],
    'POST /acomodacoes': salvar,
    'PUT /acomodacoes/7': salvar,
  })
})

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

function salvar() {
  fireEvent.click(screen.getByRole('button', { name: 'Salvar' }))
}

test('a lista mostra também as que não estão ativas', async () => {
  await abrir('/painel/acomodacoes')

  const linha = within((await screen.findByRole('link', { name: 'Chalé' })).closest('tr'))
  expect(linha.getByText('Em manutenção')).toBeInTheDocument()
  expect(linha.getByText(/490,50/)).toBeInTheDocument()
})

test('a lista vazia orienta quem está começando', async () => {
  acomodacoes = []
  await abrir('/painel/acomodacoes')

  expect(await screen.findByText('Nenhuma acomodação cadastrada.')).toBeInTheDocument()
})

test('cadastra e volta à lista com um aviso, que some do histórico', async () => {
  const router = await abrir('/painel/acomodacoes/nova')
  await preencher('Nome', 'Cabana')
  await preencher('Descrição', 'Perto do lago')
  await preencher('Máximo de hóspedes', '4')
  await preencher('Valor da diária (R$)', '720.50')
  salvar()

  expect(await screen.findByText('Cabana: dados salvos.')).toBeInTheDocument()
  expect(router.state.location.pathname).toBe('/painel/acomodacoes')
  expect(router.state.location.state).toBeNull()
  expect(recebido).toEqual({
    nome: 'Cabana',
    descricao: 'Perto do lago',
    fotoUrl: null,
    capacidade: 4,
    valorDiaria: 720.5,
    horarioCheckin: '14:00',
    horarioCheckout: '10:00',
    situacao: 'ATIVA',
  })
})

test('a edição começa com os dados atuais', async () => {
  await abrir('/painel/acomodacoes/7')

  expect(await screen.findByLabelText('Nome')).toHaveValue('Chalé')
  expect(screen.getByLabelText('Horário de entrada')).toHaveValue('14:00')
  expect(screen.getByLabelText('Situação')).toHaveValue('MANUTENCAO')

  await preencher('Situação', 'ATIVA')
  salvar()
  expect(await screen.findByText('Chalé: dados salvos.')).toBeInTheDocument()
  expect(recebido).toMatchObject({ situacao: 'ATIVA', valorDiaria: 490.5 })
})

test('mostra o erro no campo e mantém o que foi digitado', async () => {
  respostaAoSalvar = [400, { detail: 'Há campos inválidos.', erros: { fotoUrl: 'Endereço inválido' } }]
  await abrir('/painel/acomodacoes/7')
  await preencher('Nome', 'Chalé Novo')
  salvar()

  expect(await screen.findByRole('alert')).toHaveTextContent('Há campos inválidos.')
  expect(screen.getByLabelText(/Endereço da foto/)).toBeInvalid()
  expect(screen.getByLabelText(/Endereço da foto/)).toHaveAccessibleDescription(/Endereço inválido/)
  expect(screen.getByLabelText('Nome')).toHaveValue('Chalé Novo')
  expect(screen.getByRole('button', { name: 'Salvar' })).toBeEnabled()
})

test('mostra a recusa da API ao desativar com reserva em aberto', async () => {
  respostaAoSalvar = [409, { detail: 'Finalize ou cancele as reservas em aberto antes de desativar.' }]
  await abrir('/painel/acomodacoes/7')
  await preencher('Situação', 'INATIVA')
  salvar()

  expect(await screen.findByRole('alert')).toHaveTextContent('Finalize ou cancele as reservas')
})

test('avisa quando a acomodação não existe', async () => {
  await abrir('/painel/acomodacoes/99')

  expect(await screen.findByText(/Acomodação não encontrada/)).toBeInTheDocument()
})

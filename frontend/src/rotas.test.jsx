import { fireEvent, render, screen } from '@testing-library/react'
// No Node, 'react-router/dom' carregaria uma segunda cópia da biblioteca, sem acesso às rotas.
import { createMemoryRouter, RouterProvider } from 'react-router'
import { beforeEach, expect, test, vi } from 'vitest'

import { rotas } from './rotas.jsx'
import { ErroApi } from './services/api.js'
import { listarAcomodacoes } from './services/acomodacoes.js'

vi.mock('./services/acomodacoes.js', () => ({
  listarAcomodacoes: vi.fn(),
  listarDisponiveis: vi.fn(),
}))

const CHALE = {
  id: 1,
  nome: 'Chalé',
  descricao: 'Vista para o vale',
  fotoUrl: null,
  capacidade: 2,
  valorDiaria: 490,
  horarioCheckin: '14:00:00',
  horarioCheckout: '10:00:00',
}

function abrir(endereco) {
  render(<RouterProvider router={createMemoryRouter(rotas, { initialEntries: [endereco] })} />)
}

beforeEach(() => {
  listarAcomodacoes.mockReset().mockResolvedValue([CHALE])
})

test('o início mostra as acomodações', async () => {
  abrir('/')

  expect(await screen.findByRole('heading', { name: 'Chalé' })).toBeInTheDocument()
  expect(screen.getByText(/490,00/)).toBeInTheDocument()
  expect(screen.getByText(/Até 2 hóspedes/)).toBeInTheDocument()
})

test('o início avisa quando não há acomodações', async () => {
  listarAcomodacoes.mockResolvedValue([])
  abrir('/')

  expect(await screen.findByText(/Nenhuma acomodação/)).toBeInTheDocument()
})

test('depois de uma falha, é possível tentar novamente', async () => {
  listarAcomodacoes.mockRejectedValueOnce(new ErroApi('Sem conexão'))
  abrir('/')

  expect(await screen.findByRole('alert')).toHaveTextContent('Sem conexão')
  fireEvent.click(screen.getByRole('button', { name: 'Tentar novamente' }))

  expect(await screen.findByRole('heading', { name: 'Chalé' })).toBeInTheDocument()
  expect(screen.queryByRole('alert')).not.toBeInTheDocument()
})

test('o painel tem a própria moldura', async () => {
  abrir('/painel')

  expect(await screen.findByRole('heading', { name: 'Painel' })).toBeInTheDocument()
  expect(screen.getByRole('link', { name: 'Ver site' })).toBeInTheDocument()
})

test('um endereço desconhecido mostra a página não encontrada', async () => {
  abrir('/nao-existe')

  expect(await screen.findByRole('heading', { name: 'Página não encontrada' })).toBeInTheDocument()
})

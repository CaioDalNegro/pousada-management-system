import { fireEvent, render, screen } from '@testing-library/react'
import { createMemoryRouter, RouterProvider } from 'react-router'
import { beforeEach, expect, test, vi } from 'vitest'

import { criarToken, simularApi } from '../../../test/apiFalsa.js'

const BRUNO = { id: 5, nome: 'Bruno Reis', documento: '11122233344', telefone: '(48) 90000-0000', email: null }
const CARLA = { id: 6, nome: 'Carla Dias', documento: 'AB12345', telefone: '48911111111', email: 'c@teste.com' }

let respostaAoSalvar
let recebido

function pagina(itens, numero = 0, totalPaginas = 1) {
  return () => [200, { itens, pagina: numero, tamanho: 20, totalItens: itens.length, totalPaginas }]
}

beforeEach(() => {
  respostaAoSalvar = null
  recebido = null
  const salvar = ({ corpo }) => {
    recebido = corpo
    return respostaAoSalvar ?? [200, { ...corpo, id: 5 }]
  }
  simularApi({
    'POST /auth/renovacao': () => [200, { token: criarToken(1) }],
    'GET /auth/me': () => [200, { id: 1, nome: 'Ana', perfil: 'RECEPCIONISTA' }],
    'GET /hospedes?pagina=0': pagina([BRUNO], 0, 2),
    'GET /hospedes?pagina=1': pagina([CARLA], 1, 2),
    'GET /hospedes?pagina=8': pagina([], 8, 2),
    'GET /hospedes?busca=carla&pagina=0': pagina([CARLA]),
    'GET /hospedes?busca=z%C3%A9&pagina=0': pagina([], 0, 0),
    'GET /hospedes/5': () => [200, BRUNO],
    'GET /hospedes/99': () => [404, { detail: 'Hóspede não encontrado.' }],
    'POST /hospedes': salvar,
    'PUT /hospedes/5': salvar,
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

function clicar(nome) {
  fireEvent.click(screen.getByRole('button', { name: nome }))
}

test('a recepção vê os hóspedes e passa de página', async () => {
  await abrir('/painel/hospedes')

  expect(await screen.findByRole('link', { name: 'Bruno Reis' })).toBeInTheDocument()
  expect(screen.getByText('111.222.333-44')).toBeInTheDocument()
  expect(screen.queryByRole('link', { name: 'Anterior' })).not.toBeInTheDocument()

  fireEvent.click(screen.getByRole('link', { name: 'Próxima' }))
  expect(await screen.findByRole('link', { name: 'Carla Dias' })).toBeInTheDocument()
  // Só um CPF recebe pontuação.
  expect(screen.getByText('AB12345')).toBeInTheDocument()
  expect(screen.queryByRole('link', { name: 'Próxima' })).not.toBeInTheDocument()
})

test('a busca volta à primeira página e fica no endereço', async () => {
  const router = await abrir('/painel/hospedes?pagina=2')
  await preencher('Nome ou documento', ' carla ')
  clicar('Buscar')

  expect(await screen.findByText('1 hóspede')).toBeInTheDocument()
  expect(router.state.location.search).toBe('?busca=carla')
})

test('sem resultado, oferece ver todos', async () => {
  await abrir('/painel/hospedes?busca=z%C3%A9')

  expect(await screen.findByText(/Nenhum hóspede encontrado/)).toBeInTheDocument()
  expect(screen.getByLabelText('Nome ou documento')).toHaveValue('zé')

  fireEvent.click(screen.getByRole('link', { name: 'Ver todos' }))
  expect(await screen.findByRole('link', { name: 'Bruno Reis' })).toBeInTheDocument()
  expect(screen.getByLabelText('Nome ou documento')).toHaveValue('')
})

test('uma página que não existe não diz que não há cadastros', async () => {
  await abrir('/painel/hospedes?pagina=9')

  expect(await screen.findByText(/Nenhum hóspede encontrado/)).toBeInTheDocument()
})

test('cadastra um hóspede sem e-mail', async () => {
  await abrir('/painel/hospedes/novo')
  await preencher('Nome completo', 'Davi')
  await preencher('Documento', '555.666.777-88')
  await preencher('Telefone', '(48) 90000-0000')
  clicar('Salvar')

  expect(await screen.findByText('Davi: dados salvos.')).toBeInTheDocument()
  expect(recebido).toEqual({
    nome: 'Davi',
    documento: '555.666.777-88',
    telefone: '(48) 90000-0000',
    email: null,
  })
})

test('edita e mostra a recusa de documento repetido', async () => {
  respostaAoSalvar = [409, { detail: 'Já existe um hóspede com este documento.' }]
  await abrir('/painel/hospedes/5')

  expect(await screen.findByLabelText('Documento')).toHaveValue('111.222.333-44')
  await preencher('Documento', 'AB-12345')
  clicar('Salvar')

  expect(await screen.findByRole('alert')).toHaveTextContent('Já existe um hóspede com este documento.')
  expect(screen.getByLabelText('Documento')).toHaveValue('AB-12345')
})

test('avisa quando o hóspede não existe', async () => {
  await abrir('/painel/hospedes/99')

  expect(await screen.findByRole('alert')).toHaveTextContent('Hóspede não encontrado.')
})

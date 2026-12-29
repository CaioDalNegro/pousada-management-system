import { fireEvent, render, screen, within } from '@testing-library/react'
import { createMemoryRouter, RouterProvider } from 'react-router'
import { beforeEach, expect, test, vi } from 'vitest'

import { criarToken, simularApi } from '../../../test/apiFalsa.js'
import { hoje, somarDias } from '../../../utils/datas.js'

const HOJE = hoje()
const DEPOIS = somarDias(HOJE, 2)
const BUSCA = `entrada=${HOJE}&saida=${DEPOIS}&hospedes=2`
const BRUNO = { id: 5, nome: 'Bruno Reis', documento: '11122233344', telefone: '48900000000', email: null }

function reserva(dados) {
  return {
    id: 1,
    acomodacao: { id: 7, nome: 'Chalé' },
    hospede: { id: 5, nome: 'Bruno Reis' },
    criadoPor: { id: 1, nome: 'Ana' },
    dataEntrada: HOJE,
    dataSaida: DEPOIS,
    quantidadeHospedes: 2,
    noites: 2,
    valorDiaria: 490,
    valorTotal: 980,
    status: 'CONFIRMADA',
    checkinEm: null,
    checkoutEm: null,
    canceladaEm: null,
    motivoCancelamento: null,
    observacoes: null,
    ...dados,
  }
}

function lista(...itens) {
  return () => [200, { itens, totalItens: itens.length, totalPaginas: 1 }]
}

let recebido

function api(rotas) {
  return simularApi({
    'POST /auth/renovacao': () => [200, { token: criarToken(1) }],
    'GET /auth/me': () => [200, { id: 1, nome: 'Ana', perfil: 'RECEPCIONISTA' }],
    [`GET /acomodacoes/disponiveis?${BUSCA}`]: () => [
      200,
      [
        { id: 7, nome: 'Chalé', capacidade: 2, valorDiaria: 490 },
        { id: 8, nome: 'Cabana', capacidade: 4, valorDiaria: 700 },
      ],
    ],
    'GET /hospedes?busca=bruno': lista(BRUNO),
    'GET /hospedes/5': () => [200, BRUNO],
    'POST /hospedes': ({ corpo }) => [201, { ...corpo, id: 5 }],
    'POST /reservas': ({ corpo }) => {
      recebido = corpo
      return [201, reserva()]
    },
    'GET /reservas/1': () => [200, reserva()],
    ...rotas,
  })
}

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

beforeEach(() => {
  recebido = null
  vi.stubGlobal('confirm', vi.fn(() => true))
})

test('o início mostra o que está pendente hoje e destaca os atrasos', async () => {
  const ontem = somarDias(HOJE, -1)
  api({
    [`GET /reservas?status=CONFIRMADA&ate=${HOJE}&tamanho=100`]: lista(reserva()),
    [`GET /reservas?status=HOSPEDADA&ate=${HOJE}&tamanho=100`]: lista(
      reserva({ id: 2, hospede: { id: 6, nome: 'Carla' }, status: 'HOSPEDADA', dataSaida: ontem }),
      reserva({ id: 3, hospede: { id: 7, nome: 'Davi' }, status: 'HOSPEDADA' }),
    ),
  })
  await abrir('/painel')

  const chegada = (await screen.findByRole('link', { name: 'Bruno Reis' })).closest('tr')
  expect(within(chegada).queryByText('Atrasada')).not.toBeInTheDocument()
  const saida = (await screen.findByRole('link', { name: 'Carla' })).closest('tr')
  expect(within(saida).getByText('Atrasada')).toBeInTheDocument()
  // Davi só sai depois de amanhã.
  expect(screen.queryByRole('link', { name: 'Davi' })).not.toBeInTheDocument()
})

test('a lista começa em hoje, aceita filtros e permite ver todas', async () => {
  api({
    [`GET /reservas?de=${HOJE}&pagina=0`]: lista(),
    'GET /reservas?status=CANCELADA&pagina=0': lista(reserva({ status: 'CANCELADA' })),
    'GET /reservas?pagina=0': lista(reserva(), reserva({ id: 2 })),
  })
  await abrir('/painel/reservas')
  expect(await screen.findByText(/Nenhuma reserva encontrada/)).toBeInTheDocument()
  expect(screen.getByLabelText('De')).toHaveValue(HOJE)

  fireEvent.click(screen.getByRole('link', { name: 'Ver todas' }))
  expect(await screen.findByText('2 reservas')).toBeInTheDocument()

  await preencher('Status', 'CANCELADA')
  await clicar('Filtrar')
  expect(await screen.findByText('1 reserva')).toBeInTheDocument()
})

test('cria uma reserva com hóspede já cadastrado', async () => {
  api()
  const router = await abrir('/painel/reservas/nova')
  await preencher('Entrada', HOJE)
  await preencher('Saída', DEPOIS)
  await clicar('Buscar')

  fireEvent.click(await screen.findByRole('radio', { name: /Chalé/ }))
  expect(screen.queryByRole('button', { name: 'Criar reserva' })).not.toBeInTheDocument()
  await preencher('Nome ou documento', 'bruno')
  await clicar('Procurar')
  await clicar(/Bruno Reis/)
  await preencher('Observações (opcional)', 'Chega tarde')
  await clicar('Criar reserva')

  expect(await screen.findByText('Reserva criada.')).toBeInTheDocument()
  expect(router.state.location.pathname).toBe('/painel/reservas/1')
  expect(recebido).toEqual({
    acomodacaoId: 7,
    hospedeId: 5,
    dataEntrada: HOJE,
    dataSaida: DEPOIS,
    quantidadeHospedes: 2,
    observacoes: 'Chega tarde',
  })
})

test('cadastrar o hóspede no meio da reserva mantém as escolhas', async () => {
  api()
  await abrir(`/painel/reservas/nova?${BUSCA}&acomodacao=8`)
  fireEvent.click(await screen.findByRole('link', { name: 'Cadastrar novo hóspede' }))
  await preencher('Nome completo', 'Bruno Reis')
  await preencher('Documento', '111.222.333-44')
  await preencher('Telefone', '48900000000')
  await clicar('Salvar')

  expect(await screen.findByText('Bruno Reis')).toBeInTheDocument()
  expect(await screen.findByRole('radio', { name: /Cabana/ })).toBeChecked()
  expect(screen.getByText(/^R\$\s1\.400,00$/)).toBeInTheDocument()
})

test('uma acomodação que não está livre não fica selecionada', async () => {
  api()
  await abrir(`/painel/reservas/nova?${BUSCA}&acomodacao=99&hospede=5`)

  expect(await screen.findByText(/Escolha a acomodação e o hóspede/)).toBeInTheDocument()
})

test('mostra a recusa quando outra pessoa reservou antes', async () => {
  api({ 'POST /reservas': () => [409, { detail: 'A acomodação já está reservada neste período.' }] })
  await abrir(`/painel/reservas/nova?${BUSCA}&acomodacao=7&hospede=5`)
  await clicar('Criar reserva')

  expect(await screen.findByRole('alert')).toHaveTextContent('já está reservada')
})

test('faz o check-in e passa a oferecer o check-out', async () => {
  const chamadas = api({
    'POST /reservas/1/checkin': () => [
      200,
      reserva({ status: 'HOSPEDADA', checkinEm: '2027-01-10T17:30:00Z' }),
    ],
  })
  await abrir('/painel/reservas/1')

  // Desistir na pergunta não envia nada.
  window.confirm.mockReturnValueOnce(false)
  await clicar('Fazer check-in')
  expect(chamadas.contar('POST /reservas/1/checkin')).toBe(0)

  await clicar('Fazer check-in')
  expect(await screen.findByText('Hospedada')).toBeInTheDocument()
  expect(screen.getByText('10/01/2027, 14:30')).toBeInTheDocument()
  expect(screen.getByRole('button', { name: 'Fazer check-out' })).toBeInTheDocument()
  expect(screen.queryByText('Cancelar reserva')).not.toBeInTheDocument()
})

test('mostra por que o check-in foi recusado', async () => {
  api({ 'POST /reservas/1/checkin': () => [409, { detail: 'O hóspede anterior ainda não fez o check-out.' }] })
  await abrir('/painel/reservas/1')
  await clicar('Fazer check-in')

  expect(await screen.findByRole('alert')).toHaveTextContent('hóspede anterior')
})

test('antes do dia da entrada, não oferece o check-in', async () => {
  api({ 'GET /reservas/1': () => [200, reserva({ dataEntrada: somarDias(HOJE, 1) })] })
  await abrir('/painel/reservas/1')

  expect(await screen.findByText(/poderá ser feito a partir de/)).toBeInTheDocument()
  expect(screen.queryByRole('button', { name: 'Fazer check-in' })).not.toBeInTheDocument()
})

test('cancela com motivo e encerra as ações', async () => {
  api({
    'POST /reservas/1/cancelamento': ({ corpo }) => [
      200,
      reserva({ status: 'CANCELADA', canceladaEm: '2027-01-10T17:30:00Z', motivoCancelamento: corpo.motivo }),
    ],
  })
  await abrir('/painel/reservas/1')
  await preencher('Motivo do cancelamento', 'Desistiu')
  fireEvent.click(screen.getByText('Confirmar cancelamento'))

  expect(await screen.findByText(/Motivo: Desistiu/)).toBeInTheDocument()
  expect(screen.queryByRole('button', { name: /Fazer/ })).not.toBeInTheDocument()
})

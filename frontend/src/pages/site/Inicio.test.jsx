import { fireEvent, render, screen, waitFor } from '@testing-library/react'
import { createMemoryRouter, RouterProvider } from 'react-router'
import { beforeEach, expect, test, vi } from 'vitest'

import { rotas } from '../../rotas.jsx'
import { listarAcomodacoes, listarDisponiveis } from '../../services/acomodacoes.js'
import { hoje, somarDias } from '../../utils/datas.js'
import { formatarData } from '../../utils/formatos.js'

vi.mock('../../services/acomodacoes.js', () => ({
  listarAcomodacoes: vi.fn(),
  listarDisponiveis: vi.fn(),
}))

const ENTRADA = somarDias(hoje(), 10)
const SAIDA = somarDias(hoje(), 12)

function acomodacao(id, nome) {
  return {
    id,
    nome,
    descricao: 'Descrição',
    fotoUrl: null,
    capacidade: 2,
    valorDiaria: 490,
    horarioCheckin: '14:00:00',
    horarioCheckout: '10:00:00',
  }
}

function abrir(endereco = '/') {
  const router = createMemoryRouter(rotas, { initialEntries: [endereco] })
  render(<RouterProvider router={router} />)
  return router
}

function preencher(rotulo, valor) {
  fireEvent.change(screen.getByLabelText(rotulo), { target: { value: valor } })
}

async function mensagemWhatsapp() {
  const link = await screen.findByRole('link', { name: /Reservar pelo WhatsApp/ })
  return new URL(link.href).searchParams.get('text')
}

beforeEach(() => {
  listarAcomodacoes.mockReset().mockResolvedValue([acomodacao(1, 'Chalé'), acomodacao(2, 'Cabana')])
  listarDisponiveis.mockReset().mockResolvedValue([acomodacao(1, 'Chalé')])
})

test('a busca mostra só as livres, com o total e a mensagem pronta', async () => {
  const router = abrir()
  await screen.findByRole('heading', { name: 'Cabana' })

  preencher('Entrada', ENTRADA)
  preencher('Saída', SAIDA)
  preencher('Hóspedes', '1')
  fireEvent.click(screen.getByRole('button', { name: 'Buscar' }))

  expect(await screen.findByText(/Total de R\$\s980,00 por 2 noites/)).toBeInTheDocument()
  expect(screen.queryByRole('heading', { name: 'Cabana' })).not.toBeInTheDocument()
  expect(listarDisponiveis.mock.calls[0][0]).toEqual({ entrada: ENTRADA, saida: SAIDA, hospedes: 1 })
  expect(router.state.location.search).toBe(`?entrada=${ENTRADA}&saida=${SAIDA}&hospedes=1`)
  expect(screen.getByRole('heading', { name: 'Acomodações livres' })).toHaveFocus()
  expect(await mensagemWhatsapp()).toBe(
    `Olá! Gostaria de reservar a acomodação "Chalé" de ${formatarData(ENTRADA)} a ${formatarData(SAIDA)}, para 1 hóspede.`,
  )
})

test('um endereço compartilhado já abre com a busca, que pode ser desfeita', async () => {
  abrir(`/?entrada=${ENTRADA}&saida=${SAIDA}&hospedes=2`)

  expect(await screen.findByText(/Total de/)).toBeInTheDocument()
  expect(screen.getByLabelText('Entrada')).toHaveValue(ENTRADA)

  fireEvent.click(screen.getByRole('button', { name: 'Ver todas' }))
  expect(await screen.findByRole('heading', { name: 'Cabana' })).toBeInTheDocument()
  expect(screen.getByLabelText('Entrada')).toHaveValue('')
})

test('avisa quando nada está livre', async () => {
  listarDisponiveis.mockResolvedValue([])
  abrir(`/?entrada=${ENTRADA}&saida=${SAIDA}&hospedes=2`)

  expect(await screen.findByText(/Nenhuma acomodação livre/)).toBeInTheDocument()
})

test('ignora uma busca inválida no endereço', async () => {
  abrir('/?entrada=2027-02-30&saida=abc&hospedes=-1')

  expect(await screen.findByRole('heading', { name: 'Cabana' })).toBeInTheDocument()
  expect(listarDisponiveis).not.toHaveBeenCalled()
})

test('mudar a entrada para depois da saída empurra a saída', async () => {
  abrir()
  preencher('Entrada', ENTRADA)
  preencher('Saída', SAIDA)
  preencher('Entrada', somarDias(SAIDA, 3))

  expect(screen.getByLabelText('Saída')).toHaveValue(somarDias(SAIDA, 4))
  await screen.findByRole('heading', { name: 'Chalé' })
})

test('sem busca, a mensagem pergunta pelas datas', async () => {
  listarAcomodacoes.mockResolvedValue([acomodacao(1, 'Chalé')])
  abrir()

  expect(await mensagemWhatsapp()).toContain('Quais datas estão disponíveis?')
})

test('os links das seções preservam a busca', async () => {
  // O jsdom não implementa rolagem.
  Element.prototype.scrollIntoView = vi.fn()
  const router = abrir(`/?entrada=${ENTRADA}&saida=${SAIDA}&hospedes=2`)
  await screen.findByText(/Total de/)
  fireEvent.click(screen.getByRole('link', { name: 'Contato' }))

  await waitFor(() => expect(router.state.location.hash).toBe('#contato'))
  expect(router.state.location.search).toContain(ENTRADA)
})

test('troca uma foto que não carrega pelo desenho', async () => {
  listarAcomodacoes.mockResolvedValue([{ ...acomodacao(1, 'Chalé'), fotoUrl: 'https://exemplo.com/x.jpg' }])
  abrir()

  fireEvent.error(await screen.findByRole('img', { name: 'Chalé' }))
  expect(screen.queryByRole('img', { name: 'Chalé' })).not.toBeInTheDocument()
})

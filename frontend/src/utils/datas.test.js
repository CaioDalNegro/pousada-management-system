import { afterEach, expect, test, vi } from 'vitest'

import { contarNoites, dataValida, hoje, somarDias } from './datas.js'

afterEach(() => vi.useRealTimers())

test('hoje segue o horário de Brasília', () => {
  vi.useFakeTimers()
  // 1h da manhã em UTC ainda é 22h do dia anterior em Brasília.
  vi.setSystemTime(new Date('2027-01-01T01:00:00Z'))
  expect(hoje()).toBe('2026-12-31')
})

test('soma dias e conta noites na virada do mês e do ano', () => {
  expect(somarDias('2026-12-31', 1)).toBe('2027-01-01')
  expect(somarDias('2028-02-28', 1)).toBe('2028-02-29')
  expect(contarNoites('2026-12-30', '2027-01-02')).toBe(3)
})

test('recusa datas malformadas ou inexistentes', () => {
  expect(dataValida('2027-01-10')).toBe(true)
  for (const texto of [null, '', '10/01/2027', '2027-13-01', '2027-02-30']) {
    expect(dataValida(texto)).toBe(false)
  }
})

const moeda = new Intl.NumberFormat('pt-BR', { style: 'currency', currency: 'BRL' })

const dataHora = new Intl.DateTimeFormat('pt-BR', {
  dateStyle: 'short',
  timeStyle: 'short',
  timeZone: 'America/Sao_Paulo',
})

/** "2027-01-10T17:30:00Z" → "10/01/2027, 14:30", no horário da pousada */
export function formatarDataHora(momento) {
  return dataHora.format(new Date(momento))
}

/** 490 → "R$ 490,00" */
export function formatarMoeda(valor) {
  return moeda.format(valor)
}

/** "2027-01-10" → "10/01/2027" */
export function formatarData(data) {
  return data.split('-').reverse().join('/')
}

/** "14:00:00" → "14:00" */
export function formatarHora(hora) {
  return hora.slice(0, 5)
}

/** "11122233344" → "111.222.333-44". Outros documentos, como passaporte, ficam como estão. */
export function formatarDocumento(documento) {
  return documento.replace(/^(\d{3})(\d{3})(\d{3})(\d{2})$/, '$1.$2.$3-$4')
}

/** (2, 'noite', 'noites') → "2 noites" */
export function contar(quantidade, singular, plural) {
  return `${quantidade} ${quantidade === 1 ? singular : plural}`
}

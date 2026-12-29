/*
 * As datas circulam como texto no formato da API e do <input type="date">: AAAA-MM-DD.
 * Assim, o fuso do navegador nunca muda o dia, e comparar textos equivale a comparar datas.
 */

const UM_DIA = 24 * 60 * 60 * 1000

// O formato sueco é AAAA-MM-DD.
const formatoIso = new Intl.DateTimeFormat('sv-SE', { timeZone: 'America/Sao_Paulo' })

/** O dia atual na pousada, igual ao considerado pela API. */
export function hoje() {
  return formatoIso.format(new Date())
}

export function somarDias(data, dias) {
  return new Date(Date.parse(data) + dias * UM_DIA).toISOString().slice(0, 10)
}

export function contarNoites(entrada, saida) {
  return (Date.parse(saida) - Date.parse(entrada)) / UM_DIA
}

/** Recusa textos fora do formato e dias que não existem, como 2027-02-30. */
export function dataValida(texto) {
  if (!/^\d{4}-\d{2}-\d{2}$/.test(texto ?? '')) {
    return false
  }
  return !Number.isNaN(Date.parse(texto)) && somarDias(texto, 0) === texto
}

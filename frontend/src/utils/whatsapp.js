import { site } from '../config/site.js'
import { contar, formatarData } from './formatos.js'

/** Endereço que abre uma conversa com a pousada, com a mensagem já escrita. */
export function linkWhatsapp(mensagem) {
  return `https://wa.me/${site.whatsapp}?text=${encodeURIComponent(mensagem)}`
}

/** @param busca datas e hóspedes escolhidos, ou null se a pessoa ainda não buscou */
export function mensagemReserva(acomodacao, busca) {
  const inicio = `Olá! Gostaria de reservar a acomodação "${acomodacao.nome}"`
  if (!busca) {
    return `${inicio}. Quais datas estão disponíveis?`
  }
  const { entrada, saida, hospedes } = busca
  return `${inicio} de ${formatarData(entrada)} a ${formatarData(saida)}, para ${contar(hospedes, 'hóspede', 'hóspedes')}.`
}

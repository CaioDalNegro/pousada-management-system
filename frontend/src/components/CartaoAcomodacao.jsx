import { useState } from 'react'

import { contarNoites } from '../utils/datas.js'
import { contar, formatarHora, formatarMoeda } from '../utils/formatos.js'
import { linkWhatsapp, mensagemReserva } from '../utils/whatsapp.js'
import estilos from './CartaoAcomodacao.module.css'

/** @param busca datas e hóspedes escolhidos, ou null. Com ela, o cartão mostra o total. */
export default function CartaoAcomodacao({ acomodacao, busca }) {
  const { nome, descricao, fotoUrl, capacidade, valorDiaria, horarioCheckin, horarioCheckout } = acomodacao
  const noites = busca && contarNoites(busca.entrada, busca.saida)

  return (
    <article className={estilos.cartao}>
      <Foto url={fotoUrl} nome={nome} />
      <div className={estilos.conteudo}>
        <h3>{nome}</h3>
        <p className={estilos.descricao}>{descricao}</p>
        <p className={estilos.detalhes}>
          Até {contar(capacidade, 'hóspede', 'hóspedes')}
          <br />
          Entrada às {formatarHora(horarioCheckin)}, saída até {formatarHora(horarioCheckout)}
        </p>
        <p className={estilos.preco}>
          <span>
            <strong>{formatarMoeda(valorDiaria)}</strong> por noite
          </span>
          {busca && (
            <span>
              Total de {formatarMoeda(valorDiaria * noites)} por {contar(noites, 'noite', 'noites')}
            </span>
          )}
        </p>
        <a
          className="botao"
          href={linkWhatsapp(mensagemReserva(acomodacao, busca))}
          target="_blank"
          rel="noreferrer"
        >
          Reservar pelo WhatsApp
          <span className="somente-leitor">: {nome}</span>
        </a>
      </div>
    </article>
  )
}

/** Mostra um desenho quando não há foto ou quando ela não carrega. */
function Foto({ url, nome }) {
  const [falhou, setFalhou] = useState(false)

  if (url && !falhou) {
    return (
      <img className={estilos.foto} src={url} alt={nome} loading="lazy" onError={() => setFalhou(true)} />
    )
  }
  return (
    <div className={`${estilos.foto} ${estilos.semFoto}`} aria-hidden="true">
      <svg viewBox="0 0 48 48" width="56" height="56">
        <path
          d="M7 24 24 9l17 15M12 21v18h24V21M20 39V28h8v11"
          fill="none"
          stroke="currentColor"
          strokeWidth="2.5"
          strokeLinecap="round"
          strokeLinejoin="round"
        />
      </svg>
    </div>
  )
}

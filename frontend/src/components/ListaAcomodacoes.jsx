import { useCallback } from 'react'

import { useConsulta } from '../hooks/useConsulta.js'
import { listarAcomodacoes, listarDisponiveis } from '../services/acomodacoes.js'
import Carregando from './Carregando.jsx'
import CartaoAcomodacao from './CartaoAcomodacao.jsx'
import estilos from './ListaAcomodacoes.module.css'
import MensagemErro from './MensagemErro.jsx'

/** Sem busca, lista todas as acomodações; com ela, somente as livres no período. */
export default function ListaAcomodacoes({ busca }) {
  const consultar = useCallback(
    (signal) => (busca ? listarDisponiveis(busca, signal) : listarAcomodacoes(signal)),
    [busca],
  )
  const { dados: acomodacoes, erro, carregando, recarregar } = useConsulta(consultar)

  if (carregando) {
    return <Carregando />
  }
  if (erro) {
    return <MensagemErro mensagem={erro.message} aoTentarNovamente={recarregar} />
  }
  if (acomodacoes.length === 0) {
    return (
      <p className="aviso" role="status">
        {busca
          ? 'Nenhuma acomodação livre para esta busca. Tente outras datas ou menos hóspedes.'
          : 'Nenhuma acomodação disponível no momento.'}
      </p>
    )
  }
  return (
    <ul className={estilos.lista}>
      {acomodacoes.map((acomodacao) => (
        <li key={acomodacao.id}>
          <CartaoAcomodacao acomodacao={acomodacao} busca={busca} />
        </li>
      ))}
    </ul>
  )
}

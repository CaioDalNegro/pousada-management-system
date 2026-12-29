import { useCallback } from 'react'
import { Link } from 'react-router'

import Carregando from '../../components/Carregando.jsx'
import MensagemErro from '../../components/MensagemErro.jsx'
import TabelaReservas from '../../components/TabelaReservas.jsx'
import { useSessao } from '../../contexts/SessaoContext.js'
import { useConsulta } from '../../hooks/useConsulta.js'
import { listarReservas } from '../../services/reservas.js'
import { hoje } from '../../utils/datas.js'
import estilos from './Visao.module.css'

/** Página inicial do painel, com o que a recepção precisa resolver hoje. */
export default function Visao() {
  const { funcionario } = useSessao()

  return (
    <>
      <div className="titulo">
        <h1>Olá, {funcionario.nome.split(' ')[0]}</h1>
        <Link to="/painel/reservas/nova" className="botao">
          Nova reserva
        </Link>
      </div>
      <Movimento
        titulo="Chegadas"
        vazio="Nenhuma chegada pendente."
        status="CONFIRMADA"
        campoData="dataEntrada"
      />
      <Movimento
        titulo="Saídas"
        vazio="Nenhuma saída pendente."
        status="HOSPEDADA"
        campoData="dataSaida"
      />
    </>
  )
}

/** Reservas no status informado cuja data já chegou, inclusive as atrasadas de dias anteriores. */
function Movimento({ titulo, vazio, status, campoData }) {
  const consultar = useCallback(
    (signal) => listarReservas({ status, ate: hoje(), tamanho: 100 }, signal),
    [status],
  )
  const { dados, erro, carregando, recarregar } = useConsulta(consultar)
  const pendentes = dados?.itens.filter((reserva) => reserva[campoData] <= hoje())

  return (
    <section className={estilos.secao}>
      <h2>{titulo}</h2>
      {carregando && <Carregando />}
      {erro && <MensagemErro mensagem={erro.message} aoTentarNovamente={recarregar} />}
      {pendentes?.length === 0 && <p className="aviso">{vazio}</p>}
      {pendentes?.length > 0 && <TabelaReservas reservas={pendentes} />}
    </section>
  )
}

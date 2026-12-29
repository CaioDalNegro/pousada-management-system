import { useCallback, useState } from 'react'
import { Link, useParams } from 'react-router'

import Carregando from '../../../components/Carregando.jsx'
import MensagemErro from '../../../components/MensagemErro.jsx'
import { statusReserva } from '../../../config/situacoes.js'
import { useAviso } from '../../../hooks/useAviso.js'
import { useConsulta } from '../../../hooks/useConsulta.js'
import { buscarReserva } from '../../../services/reservas.js'
import { contar, formatarData, formatarDataHora, formatarMoeda } from '../../../utils/formatos.js'
import Acoes from './Acoes.jsx'
import estilos from './Detalhes.module.css'

export default function Detalhes() {
  const { id } = useParams()
  const aviso = useAviso()
  const consultar = useCallback((signal) => buscarReserva(id, signal), [id])
  const { dados, erro, carregando, recarregar } = useConsulta(consultar)
  // Cada ação devolve a reserva atualizada, o que dispensa uma nova consulta.
  const [atualizada, setAtualizada] = useState(null)
  const reserva = atualizada ?? dados

  return (
    <>
      <h1>Reserva {id}</h1>
      {aviso && !atualizada && (
        <p className="sucesso" role="status">
          {aviso}
        </p>
      )}
      {carregando && <Carregando />}
      {erro && <MensagemErro mensagem={erro.message} aoTentarNovamente={recarregar} />}
      {reserva && (
        <>
          <Dados reserva={reserva} />
          <Acoes reserva={reserva} aoAtualizar={setAtualizada} />
        </>
      )}
    </>
  )
}

function Dados({ reserva }) {
  return (
    <dl className={estilos.dados}>
      <Item titulo="Status">
        <strong role="status">{statusReserva[reserva.status]}</strong>
      </Item>
      <Item titulo="Hóspede responsável">
        <Link to={`/painel/hospedes/${reserva.hospede.id}`}>{reserva.hospede.nome}</Link>
      </Item>
      <Item titulo="Acomodação">{reserva.acomodacao.nome}</Item>
      <Item titulo="Período">
        {formatarData(reserva.dataEntrada)} a {formatarData(reserva.dataSaida)}
      </Item>
      <Item titulo="Quantidade">{contar(reserva.quantidadeHospedes, 'hóspede', 'hóspedes')}</Item>
      <Item titulo="Total">
        {formatarMoeda(reserva.valorTotal)} ({contar(reserva.noites, 'noite', 'noites')} de{' '}
        {formatarMoeda(reserva.valorDiaria)})
      </Item>
      <Item titulo="Reservado por">{reserva.criadoPor.nome}</Item>
      {reserva.checkinEm && <Item titulo="Check-in">{formatarDataHora(reserva.checkinEm)}</Item>}
      {reserva.checkoutEm && <Item titulo="Check-out">{formatarDataHora(reserva.checkoutEm)}</Item>}
      {reserva.canceladaEm && (
        <Item titulo="Cancelada em">
          {formatarDataHora(reserva.canceladaEm)}. Motivo: {reserva.motivoCancelamento}
        </Item>
      )}
      {reserva.observacoes && <Item titulo="Observações">{reserva.observacoes}</Item>}
    </dl>
  )
}

function Item({ titulo, children }) {
  return (
    <div>
      <dt>{titulo}</dt>
      <dd>{children}</dd>
    </div>
  )
}

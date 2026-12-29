import { useCallback } from 'react'
import { Link, useSearchParams } from 'react-router'

import Campo from '../../../components/Campo.jsx'
import Carregando from '../../../components/Carregando.jsx'
import MensagemErro from '../../../components/MensagemErro.jsx'
import Paginacao from '../../../components/Paginacao.jsx'
import TabelaReservas from '../../../components/TabelaReservas.jsx'
import { statusReserva } from '../../../config/situacoes.js'
import { useConsulta } from '../../../hooks/useConsulta.js'
import { listarReservas } from '../../../services/reservas.js'
import { dataValida, hoje } from '../../../utils/datas.js'
import { contar } from '../../../utils/formatos.js'
import estilos from './Lista.module.css'

/** Lê os filtros do endereço, ignorando valores inválidos. */
function lerFiltros(parametros) {
  const lerData = (nome) => (dataValida(parametros.get(nome)) ? parametros.get(nome) : '')
  const status = parametros.get('status')
  const pagina = parametros.get('pagina') ?? ''
  return {
    status: Object.hasOwn(statusReserva, status) ? status : '',
    // Ao abrir a tela, esconde as que já passaram. Um "de" vazio no endereço mostra todas.
    de: parametros.has('de') ? lerData('de') : hoje(),
    ate: lerData('ate'),
    pagina: /^[1-9]\d{0,5}$/.test(pagina) ? Number(pagina) : 1,
  }
}

export default function Lista() {
  const [parametros, setParametros] = useSearchParams()
  const { status, de, ate, pagina } = lerFiltros(parametros)
  const chave = [status, de, ate].join('_')

  function filtrar(evento) {
    evento.preventDefault()
    setParametros(new URLSearchParams(new FormData(evento.currentTarget)))
  }

  return (
    <>
      <div className="titulo">
        <h1>Reservas</h1>
        <Link to="/painel/reservas/nova" className="botao">
          Nova reserva
        </Link>
      </div>
      {/* A key atualiza os campos quando os filtros mudam por um link ou pelo botão voltar. */}
      <form key={chave} className={estilos.filtros} role="search" onSubmit={filtrar}>
        <Campo rotulo="Status" como="select" name="status" defaultValue={status}>
          <option value="">Todos</option>
          {Object.entries(statusReserva).map(([valor, titulo]) => (
            <option key={valor} value={valor}>
              {titulo}
            </option>
          ))}
        </Campo>
        <Campo rotulo="De" type="date" name="de" defaultValue={de} />
        <Campo rotulo="Até" type="date" name="ate" defaultValue={ate} />
        <button type="submit" className="botao">
          Filtrar
        </button>
      </form>
      <Resultado key={`${chave}_${pagina}`} status={status} de={de} ate={ate} pagina={pagina} />
    </>
  )
}

function Resultado({ status, de, ate, pagina }) {
  const consultar = useCallback(
    (signal) => listarReservas({ status, de, ate, pagina: pagina - 1 }, signal),
    [status, de, ate, pagina],
  )
  const { dados, erro, carregando, recarregar } = useConsulta(consultar)

  if (carregando) {
    return <Carregando />
  }
  if (erro) {
    return <MensagemErro mensagem={erro.message} aoTentarNovamente={recarregar} />
  }
  if (dados.itens.length === 0) {
    return (
      <p className="aviso" role="status">
        <span>
          Nenhuma reserva encontrada. <Link to="?de=">Ver todas</Link>
        </span>
      </p>
    )
  }
  return (
    <>
      <p className={estilos.total} role="status">
        {contar(dados.totalItens, 'reserva', 'reservas')}
      </p>
      <TabelaReservas reservas={dados.itens} />
      <Paginacao pagina={pagina} totalPaginas={dados.totalPaginas} />
    </>
  )
}

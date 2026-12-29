import { useCallback, useState } from 'react'
import { Link, useLocation } from 'react-router'

import Campo from '../../../components/Campo.jsx'
import Carregando from '../../../components/Carregando.jsx'
import MensagemErro from '../../../components/MensagemErro.jsx'
import { useConsulta } from '../../../hooks/useConsulta.js'
import { buscarHospede, listarHospedes } from '../../../services/hospedes.js'
import { formatarDocumento } from '../../../utils/formatos.js'
import estilos from './Nova.module.css'

/** @param hospedeId escolha atual, ou null */
export default function EscolhaHospede({ hospedeId, aoEscolher }) {
  return (
    <section className={estilos.hospede}>
      <h2>Hóspede responsável</h2>
      {hospedeId ? (
        <Escolhido key={hospedeId} id={hospedeId} aoTrocar={() => aoEscolher(null)} />
      ) : (
        <Busca aoEscolher={aoEscolher} />
      )}
    </section>
  )
}

function Escolhido({ id, aoTrocar }) {
  const consultar = useCallback((signal) => buscarHospede(id, signal), [id])
  const { dados: hospede, erro, carregando } = useConsulta(consultar)

  if (carregando) {
    return <Carregando />
  }
  return (
    <p className={estilos.escolhido}>
      {erro ? (
        <span className="erro" role="alert">
          {erro.message}
        </span>
      ) : (
        <span>
          <strong>{hospede.nome}</strong>, documento {formatarDocumento(hospede.documento)}
        </span>
      )}
      <button type="button" className="botao-link" onClick={aoTrocar}>
        Trocar
      </button>
    </p>
  )
}

function Busca({ aoEscolher }) {
  const { pathname, search } = useLocation()
  const [texto, setTexto] = useState('')

  function buscar(evento) {
    evento.preventDefault()
    setTexto(new FormData(evento.currentTarget).get('busca').trim())
  }

  return (
    <>
      <form className={estilos.busca} role="search" onSubmit={buscar}>
        <Campo rotulo="Nome ou documento" type="search" name="busca" required />
        <button type="submit" className="botao">
          Procurar
        </button>
        <Link to="/painel/hospedes/novo" state={{ voltarPara: pathname + search }}>
          Cadastrar novo hóspede
        </Link>
      </form>
      {texto && <Encontrados key={texto} busca={texto} aoEscolher={aoEscolher} />}
    </>
  )
}

function Encontrados({ busca, aoEscolher }) {
  const consultar = useCallback((signal) => listarHospedes({ busca }, signal), [busca])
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
        Nenhum hóspede encontrado.
      </p>
    )
  }
  return (
    <>
      <ul className={estilos.encontrados}>
        {dados.itens.map(({ id, nome, documento }) => (
          <li key={id}>
            <button type="button" onClick={() => aoEscolher(id)}>
              <strong>{nome}</strong> <small>{formatarDocumento(documento)}</small>
            </button>
          </li>
        ))}
      </ul>
      {dados.totalItens > dados.itens.length && (
        <p className={estilos.dica}>Há mais resultados. Digite um nome mais completo ou o documento.</p>
      )}
    </>
  )
}

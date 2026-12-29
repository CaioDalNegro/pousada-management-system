import { useCallback } from 'react'
import { Link, useSearchParams } from 'react-router'

import Carregando from '../../../components/Carregando.jsx'
import MensagemErro from '../../../components/MensagemErro.jsx'
import Paginacao from '../../../components/Paginacao.jsx'
import { useAviso } from '../../../hooks/useAviso.js'
import { useConsulta } from '../../../hooks/useConsulta.js'
import { listarHospedes } from '../../../services/hospedes.js'
import { contar, formatarDocumento } from '../../../utils/formatos.js'
import estilos from './Lista.module.css'

export default function Lista() {
  const [parametros, setParametros] = useSearchParams()
  const aviso = useAviso()
  const busca = parametros.get('busca') ?? ''
  const numero = parametros.get('pagina') ?? ''
  const pagina = /^[1-9]\d{0,5}$/.test(numero) ? Number(numero) : 1

  function aoBuscar(evento) {
    evento.preventDefault()
    const texto = new FormData(evento.currentTarget).get('busca').trim()
    // Uma nova busca sempre começa na primeira página.
    setParametros(texto ? { busca: texto } : {})
  }

  return (
    <>
      <div className="titulo">
        <h1>Hóspedes</h1>
        <Link to="/painel/hospedes/novo" className="botao">
          Novo hóspede
        </Link>
      </div>
      {aviso && (
        <p className="sucesso" role="status">
          {aviso}
        </p>
      )}
      <form className={estilos.busca} role="search" onSubmit={aoBuscar}>
        <label className="campo">
          Nome ou documento
          {/* A key atualiza o campo quando a busca muda por um link ou pelo botão voltar. */}
          <input key={busca} type="search" name="busca" defaultValue={busca} />
        </label>
        <button type="submit" className="botao">
          Buscar
        </button>
      </form>
      <Resultado key={`${pagina}_${busca}`} busca={busca} pagina={pagina} />
    </>
  )
}

function Resultado({ busca, pagina }) {
  const consultar = useCallback(
    (signal) => listarHospedes({ busca, pagina: pagina - 1 }, signal),
    [busca, pagina],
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
        {busca || pagina > 1 ? (
          <span>
            Nenhum hóspede encontrado. <Link to="/painel/hospedes">Ver todos</Link>
          </span>
        ) : (
          'Nenhum hóspede cadastrado.'
        )}
      </p>
    )
  }
  return (
    <>
      <p className={estilos.total} role="status">
        {contar(dados.totalItens, 'hóspede', 'hóspedes')}
      </p>
      <div className="tabela">
        <table>
          <thead>
            <tr>
              <th scope="col">Nome</th>
              <th scope="col">Documento</th>
              <th scope="col">Telefone</th>
              <th scope="col">E-mail</th>
            </tr>
          </thead>
          <tbody>
            {dados.itens.map(({ id, nome, documento, telefone, email }) => (
              <tr key={id}>
                <td>
                  <Link to={`/painel/hospedes/${id}`}>{nome}</Link>
                </td>
                <td className={estilos.inteiro}>{formatarDocumento(documento)}</td>
                <td className={estilos.inteiro}>{telefone}</td>
                <td>{email ?? '—'}</td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
      <Paginacao pagina={pagina} totalPaginas={dados.totalPaginas} />
    </>
  )
}

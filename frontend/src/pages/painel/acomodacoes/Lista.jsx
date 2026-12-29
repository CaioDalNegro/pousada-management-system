import { Link } from 'react-router'

import Carregando from '../../../components/Carregando.jsx'
import MensagemErro from '../../../components/MensagemErro.jsx'
import { situacoesAcomodacao } from '../../../config/situacoes.js'
import { useAviso } from '../../../hooks/useAviso.js'
import { useConsulta } from '../../../hooks/useConsulta.js'
import { listarTodas } from '../../../services/gestaoAcomodacoes.js'
import { formatarMoeda } from '../../../utils/formatos.js'

export default function Lista() {
  const { dados: acomodacoes, erro, carregando, recarregar } = useConsulta(listarTodas)
  const aviso = useAviso()

  return (
    <>
      <div className="titulo">
        <h1>Acomodações</h1>
        <Link to="/painel/acomodacoes/nova" className="botao">
          Nova acomodação
        </Link>
      </div>
      {aviso && (
        <p className="sucesso" role="status">
          {aviso}
        </p>
      )}
      {carregando && <Carregando />}
      {erro && <MensagemErro mensagem={erro.message} aoTentarNovamente={recarregar} />}
      {acomodacoes?.length === 0 && <p className="aviso">Nenhuma acomodação cadastrada.</p>}
      {acomodacoes?.length > 0 && (
        <div className="tabela">
          <table>
            <thead>
              <tr>
                <th scope="col">Nome</th>
                <th scope="col">Situação</th>
                <th scope="col" className="numero">
                  Hóspedes
                </th>
                <th scope="col" className="numero">
                  Diária
                </th>
              </tr>
            </thead>
            <tbody>
              {acomodacoes.map(({ id, nome, situacao, capacidade, valorDiaria }) => (
                <tr key={id}>
                  <td>
                    <Link to={`/painel/acomodacoes/${id}`}>{nome}</Link>
                  </td>
                  <td>{situacoesAcomodacao[situacao]}</td>
                  <td className="numero">{capacidade}</td>
                  <td className="numero">{formatarMoeda(valorDiaria)}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </>
  )
}

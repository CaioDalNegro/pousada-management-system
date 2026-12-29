import { Link } from 'react-router'

import Carregando from '../../../components/Carregando.jsx'
import MensagemErro from '../../../components/MensagemErro.jsx'
import { perfis } from '../../../config/perfis.js'
import { useAviso } from '../../../hooks/useAviso.js'
import { useConsulta } from '../../../hooks/useConsulta.js'
import { listarFuncionarios } from '../../../services/funcionarios.js'

export default function Lista() {
  const { dados: funcionarios, erro, carregando, recarregar } = useConsulta(listarFuncionarios)
  const aviso = useAviso()

  return (
    <>
      <div className="titulo">
        <h1>Funcionários</h1>
        <Link to="/painel/funcionarios/novo" className="botao">
          Novo funcionário
        </Link>
      </div>
      {aviso && (
        <p className="sucesso" role="status">
          {aviso}
        </p>
      )}
      {carregando && <Carregando />}
      {erro && <MensagemErro mensagem={erro.message} aoTentarNovamente={recarregar} />}
      {/* Nunca fica vazia: quem está vendo a página também aparece nela. */}
      {funcionarios && (
        <div className="tabela">
          <table>
            <thead>
              <tr>
                <th scope="col">Nome</th>
                <th scope="col">E-mail</th>
                <th scope="col">Perfil</th>
                <th scope="col">Acesso</th>
              </tr>
            </thead>
            <tbody>
              {funcionarios.map(({ id, nome, email, perfil, ativo }) => (
                <tr key={id}>
                  <td>
                    <Link to={`/painel/funcionarios/${id}`}>{nome}</Link>
                  </td>
                  <td>{email}</td>
                  <td>{perfis[perfil]}</td>
                  <td>{ativo ? 'Ativo' : 'Desativado'}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </>
  )
}

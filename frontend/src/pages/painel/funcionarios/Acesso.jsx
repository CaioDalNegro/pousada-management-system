import BotaoAcao from '../../../components/BotaoAcao.jsx'
import { ativarFuncionario, desativarFuncionario } from '../../../services/funcionarios.js'
import estilos from './Edicao.module.css'

/** Contas não são apagadas, porque as reservas guardam quem as criou. */
export default function Acesso({ funcionario, aoAtualizar }) {
  const { id, nome, ativo } = funcionario

  return (
    <section className={estilos.secao}>
      <h2>Acesso</h2>
      <p role="status">
        {ativo
          ? 'Ativo. Se for desativado, a pessoa sai do sistema na hora e o histórico é mantido.'
          : 'Desativado. A pessoa não consegue entrar no painel.'}
      </p>
      {ativo ? (
        <BotaoAcao
          titulo="Desativar acesso"
          pergunta={`Desativar o acesso de ${nome}?`}
          executar={() => desativarFuncionario(id)}
          aoAtualizar={aoAtualizar}
        />
      ) : (
        <BotaoAcao
          titulo="Reativar acesso"
          pergunta={`Reativar o acesso de ${nome}? A senha continua a mesma.`}
          executar={() => ativarFuncionario(id)}
          aoAtualizar={aoAtualizar}
        />
      )}
    </section>
  )
}

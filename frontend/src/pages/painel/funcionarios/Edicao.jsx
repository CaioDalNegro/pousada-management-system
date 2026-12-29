import { useCallback, useState } from 'react'
import { Link, useParams } from 'react-router'

import Carregando from '../../../components/Carregando.jsx'
import MensagemErro from '../../../components/MensagemErro.jsx'
import { useSessao } from '../../../contexts/SessaoContext.js'
import { useConsulta } from '../../../hooks/useConsulta.js'
import { atualizarFuncionario, buscarFuncionario } from '../../../services/funcionarios.js'
import Acesso from './Acesso.jsx'
import estilos from './Edicao.module.css'
import Formulario from './Formulario.jsx'
import RedefinicaoSenha from './RedefinicaoSenha.jsx'

export default function Edicao() {
  const { id } = useParams()
  const { funcionario: conectado, atualizarConectado } = useSessao()
  const consultar = useCallback((signal) => buscarFuncionario(id, signal), [id])
  const { dados, erro, carregando, recarregar } = useConsulta(consultar)
  // Desativar e reativar devolvem a conta atualizada, o que dispensa uma nova consulta.
  const [atualizado, setAtualizado] = useState(null)
  const funcionario = atualizado ?? dados
  const propriaConta = funcionario?.id === conectado.id

  async function salvar(valores) {
    const salvo = await atualizarFuncionario(funcionario.id, valores)
    if (propriaConta) {
      // O nome também aparece no menu.
      atualizarConectado(salvo)
    }
    return salvo
  }

  return (
    <>
      <h1>Editar funcionário</h1>
      {carregando && <Carregando />}
      {erro && <MensagemErro mensagem={erro.message} aoTentarNovamente={recarregar} />}
      {funcionario && (
        <>
          <Formulario funcionario={funcionario} propriaConta={propriaConta} salvar={salvar} />
          {propriaConta ? (
            <p className={estilos.secao}>
              Esta é a sua conta. Para mudar a senha, use <Link to="/painel/senha">Alterar senha</Link>.
              Somente outro administrador pode desativar o seu acesso.
            </p>
          ) : (
            <>
              <RedefinicaoSenha funcionario={funcionario} />
              <Acesso funcionario={funcionario} aoAtualizar={setAtualizado} />
            </>
          )}
        </>
      )}
    </>
  )
}

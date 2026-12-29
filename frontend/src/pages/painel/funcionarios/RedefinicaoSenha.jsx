import { useState } from 'react'

import { useFormulario } from '../../../hooks/useFormulario.js'
import { redefinirSenha } from '../../../services/funcionarios.js'
import formulario from '../../../styles/formulario.module.css'
import CampoSenha from './CampoSenha.jsx'
import estilos from './Edicao.module.css'

/** Para quando a pessoa esquece a senha. Não exige a atual. */
export default function RedefinicaoSenha({ funcionario }) {
  const [concluida, setConcluida] = useState(false)
  const { campo, enviar, enviando, erro } = useFormulario({ novaSenha: '' }, async ({ novaSenha }) => {
    await redefinirSenha(funcionario.id, novaSenha)
    setConcluida(true)
  })

  return (
    <section className={estilos.secao}>
      <h2>Redefinir senha</h2>
      {concluida ? (
        <p className="sucesso" role="status">
          Senha redefinida. A senha anterior de {funcionario.nome} não funciona mais.
        </p>
      ) : (
        <>
          <p>Use se a pessoa esqueceu a senha. Ela precisará entrar de novo.</p>
          <form className={formulario.formulario} autoComplete="off" onSubmit={enviar}>
            <CampoSenha rotulo="Nova senha" {...campo('novaSenha')} />
            {erro && (
              <p className="erro" role="alert">
                {erro.message}
              </p>
            )}
            <div className={formulario.acoes}>
              <button type="submit" className="botao" disabled={enviando}>
                Redefinir senha
              </button>
            </div>
          </form>
        </>
      )}
    </section>
  )
}

import { useState } from 'react'

import Campo from '../../components/Campo.jsx'
import { useSessao } from '../../contexts/SessaoContext.js'
import { useFormulario } from '../../hooks/useFormulario.js'
import { ErroApi } from '../../services/api.js'
import { trocarSenha } from '../../services/sessao.js'
import estilos from '../../styles/formulario.module.css'

const VAZIO = { senhaAtual: '', novaSenha: '', confirmacao: '' }

/** Troca da própria senha, disponível para toda a equipe. */
export default function Senha() {
  const { funcionario } = useSessao()
  const [concluida, setConcluida] = useState(false)
  const { campo, enviar, enviando, erro } = useFormulario(
    VAZIO,
    async ({ senhaAtual, novaSenha, confirmacao }) => {
      if (novaSenha !== confirmacao) {
        throw new ErroApi('A senha não foi alterada.', 0, { confirmacao: 'As senhas não são iguais.' })
      }
      await trocarSenha(senhaAtual, novaSenha)
      setConcluida(true)
    },
  )

  if (concluida) {
    return (
      <>
        <h1>Alterar senha</h1>
        <p className="sucesso" role="status">
          Senha alterada. Você continua conectado aqui e foi desconectado dos outros navegadores.
        </p>
      </>
    )
  }
  return (
    <>
      <h1>Alterar senha</h1>
      <form className={estilos.formulario} onSubmit={enviar}>
        {/* Indica ao gerenciador de senhas do navegador qual conta atualizar. */}
        <input type="text" autoComplete="username" value={funcionario.email} readOnly hidden />
        <Campo
          rotulo="Senha atual"
          type="password"
          autoComplete="current-password"
          required
          {...campo('senhaAtual')}
        />
        <Campo
          rotulo="Nova senha"
          ajuda="De 8 a 72 caracteres."
          type="password"
          autoComplete="new-password"
          required
          minLength={8}
          maxLength={72}
          {...campo('novaSenha')}
        />
        <Campo
          rotulo="Repita a nova senha"
          type="password"
          autoComplete="new-password"
          required
          {...campo('confirmacao')}
        />
        {erro && (
          <p className="erro" role="alert">
            {erro.message}
          </p>
        )}
        <div className={estilos.acoes}>
          <button type="submit" className="botao" disabled={enviando}>
            {enviando ? 'Salvando…' : 'Alterar senha'}
          </button>
        </div>
      </form>
    </>
  )
}

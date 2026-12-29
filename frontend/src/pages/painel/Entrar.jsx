import { useState } from 'react'
import { Link, Navigate, useLocation } from 'react-router'

import { site } from '../../config/site.js'
import { useSessao } from '../../contexts/SessaoContext.js'
import estilos from './Entrar.module.css'

export default function Entrar() {
  const { funcionario, entrar } = useSessao()
  const { state } = useLocation()
  const [email, setEmail] = useState('')
  const [senha, setSenha] = useState('')
  const [erro, setErro] = useState(null)
  const [enviando, setEnviando] = useState(false)

  if (funcionario) {
    // Volta para a página que a pessoa tentou abrir antes do login.
    return <Navigate to={state?.destino ?? '/painel'} replace />
  }

  async function enviar(evento) {
    evento.preventDefault()
    setErro(null)
    setEnviando(true)
    try {
      await entrar(email, senha)
    } catch (falha) {
      setErro(falha)
      setSenha('')
      setEnviando(false)
    }
  }

  return (
    <main className={estilos.pagina}>
      <title>{`Entrar · ${site.nome}`}</title>
      <form className={estilos.formulario} onSubmit={enviar}>
        <div>
          <h1>Entrar</h1>
          <p className={estilos.descricao}>Área da equipe de {site.nome}</p>
        </div>
        {erro && (
          <p className="erro" role="alert">
            {Object.values(erro.campos ?? {})[0] ?? erro.message}
          </p>
        )}
        <label className="campo">
          E-mail
          <input
            type="email"
            autoComplete="username"
            required
            value={email}
            onChange={(evento) => setEmail(evento.target.value)}
          />
        </label>
        <label className="campo">
          Senha
          <input
            type="password"
            autoComplete="current-password"
            required
            value={senha}
            onChange={(evento) => setSenha(evento.target.value)}
          />
        </label>
        <button type="submit" className="botao" disabled={enviando}>
          {enviando ? 'Entrando…' : 'Entrar'}
        </button>
        <Link to="/">Voltar ao site</Link>
      </form>
    </main>
  )
}

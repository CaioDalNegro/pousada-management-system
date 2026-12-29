import { useState } from 'react'
import { Link, Navigate, NavLink, Outlet, useLocation } from 'react-router'

import { menuPainel } from '../config/menuPainel.js'
import { perfis } from '../config/perfis.js'
import { site } from '../config/site.js'
import { useSessao } from '../contexts/SessaoContext.js'
import estilos from './PainelLayout.module.css'

/** Moldura das páginas da equipe. Sem login, leva à tela de entrada. */
export default function PainelLayout() {
  const { funcionario, sair } = useSessao()
  const { pathname, search } = useLocation()
  const [erro, setErro] = useState(null)

  if (!funcionario) {
    return <Navigate to="/painel/entrar" state={{ destino: pathname + search }} replace />
  }

  async function aoSair() {
    setErro(null)
    try {
      await sair()
    } catch (falha) {
      setErro(falha)
    }
  }

  const ehAdmin = funcionario.perfil === 'ADMIN'

  return (
    <div className={estilos.pagina}>
      <title>{`Painel · ${site.nome}`}</title>
      <header className={estilos.lateral}>
        <strong className={estilos.marca}>{site.nome}</strong>
        <nav className={estilos.menu} aria-label="Painel">
          {menuPainel
            .filter(({ soAdmin }) => ehAdmin || !soAdmin)
            .map(({ caminho, titulo }) => (
              <NavLink key={caminho} to={caminho} end={caminho === '/painel'}>
                {titulo}
              </NavLink>
            ))}
        </nav>
        <div className={estilos.conta}>
          <span>
            {funcionario.nome}
            <small>{perfis[funcionario.perfil]}</small>
          </span>
          <Link to="/painel/senha">Alterar senha</Link>
          <Link to="/">Ver site</Link>
          <button type="button" onClick={aoSair}>
            Sair
          </button>
        </div>
      </header>
      <main className={estilos.conteudo}>
        {erro && (
          <p className="erro" role="alert">
            Você ainda está conectado. {erro.message}
          </p>
        )}
        <Outlet />
      </main>
    </div>
  )
}

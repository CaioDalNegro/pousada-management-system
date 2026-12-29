import { Link, Outlet } from 'react-router'

import { site } from '../config/site.js'
import estilos from './PainelLayout.module.css'

/** Moldura das páginas da equipe. O menu e a exigência de login entram com a autenticação. */
export default function PainelLayout() {
  return (
    <div className={estilos.pagina}>
      <title>{`Painel · ${site.nome}`}</title>
      <header className={estilos.cabecalho}>
        <strong>{site.nome} · Painel</strong>
        <Link to="/">Ver site</Link>
      </header>
      <main className={estilos.conteudo}>
        <Outlet />
      </main>
    </div>
  )
}

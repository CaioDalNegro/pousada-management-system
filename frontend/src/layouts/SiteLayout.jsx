import { Link, Outlet, ScrollRestoration, useLocation } from 'react-router'

import { site } from '../config/site.js'
import estilos from './SiteLayout.module.css'

const SECOES = [
  { hash: '#acomodacoes', titulo: 'Acomodações' },
  { hash: '#sobre', titulo: 'Sobre' },
  { hash: '#contato', titulo: 'Contato' },
]

/** Moldura das páginas públicas. */
export default function SiteLayout() {
  const { pathname, search } = useLocation()
  // Navegar entre as seções do início não pode apagar a busca feita.
  const busca = pathname === '/' ? search : ''

  return (
    <div className={estilos.pagina}>
      <title>{site.nome}</title>
      <meta name="description" content={site.descricao} />
      <header className={estilos.cabecalho}>
        <div className={`container ${estilos.barra}`}>
          <Link to="/" className={estilos.marca}>
            {site.nome}
          </Link>
          <nav className={estilos.menu} aria-label="Principal">
            {SECOES.map(({ hash, titulo }) => (
              <Link key={hash} to={{ pathname: '/', search: busca, hash }}>
                {titulo}
              </Link>
            ))}
          </nav>
        </div>
      </header>
      <main className={estilos.conteudo}>
        <Outlet />
      </main>
      <footer className={estilos.rodape}>
        <div className={`container ${estilos.barra}`}>
          <span>{site.nome}</span>
          <Link to="/painel">Área da equipe</Link>
        </div>
      </footer>
      {/* Rola até a seção do link e recupera a posição ao voltar. */}
      <ScrollRestoration />
    </div>
  )
}

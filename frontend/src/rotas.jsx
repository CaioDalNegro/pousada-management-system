import Carregando from './components/Carregando.jsx'
import SiteLayout from './layouts/SiteLayout.jsx'
import ErroInesperado from './pages/ErroInesperado.jsx'
import NaoEncontrada from './pages/NaoEncontrada.jsx'
import Inicio from './pages/site/Inicio.jsx'

/** Páginas do sistema. O site é público; o painel é da equipe. */
export const rotas = [
  {
    ErrorBoundary: ErroInesperado,
    HydrateFallback: Carregando,
    children: [
      {
        Component: SiteLayout,
        children: [
          { path: '/', Component: Inicio },
          { path: '*', Component: NaoEncontrada },
        ],
      },
      {
        path: '/painel',
        // Baixado somente ao acessar o painel, para não pesar no site.
        lazy: async () => ({ Component: (await import('./layouts/PainelLayout.jsx')).default }),
        children: [
          {
            index: true,
            lazy: async () => ({ Component: (await import('./pages/painel/Visao.jsx')).default }),
          },
        ],
      },
    ],
  },
]

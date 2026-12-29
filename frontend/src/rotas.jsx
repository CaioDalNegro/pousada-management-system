import Carregando from './components/Carregando.jsx'
import SiteLayout from './layouts/SiteLayout.jsx'
import ErroInesperado from './pages/ErroInesperado.jsx'
import NaoEncontrada from './pages/NaoEncontrada.jsx'
import Inicio from './pages/site/Inicio.jsx'

/** Baixa a página somente ao acessá-la, para que o painel não pese no site. */
function pagina(importar) {
  return async () => ({ Component: (await importar()).default })
}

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
        lazy: pagina(() => import('./components/SessaoProvider.jsx')),
        children: [
          { path: 'entrar', lazy: pagina(() => import('./pages/painel/Entrar.jsx')) },
          {
            // Daqui para baixo, somente com login.
            lazy: pagina(() => import('./layouts/PainelLayout.jsx')),
            children: [
              { index: true, lazy: pagina(() => import('./pages/painel/Visao.jsx')) },
              { path: 'senha', lazy: pagina(() => import('./pages/painel/Senha.jsx')) },
              { path: 'reservas', lazy: pagina(() => import('./pages/painel/reservas/Lista.jsx')) },
              { path: 'reservas/nova', lazy: pagina(() => import('./pages/painel/reservas/Nova.jsx')) },
              { path: 'reservas/:id', lazy: pagina(() => import('./pages/painel/reservas/Detalhes.jsx')) },
              { path: 'hospedes', lazy: pagina(() => import('./pages/painel/hospedes/Lista.jsx')) },
              { path: 'hospedes/novo', lazy: pagina(() => import('./pages/painel/hospedes/Novo.jsx')) },
              { path: 'hospedes/:id', lazy: pagina(() => import('./pages/painel/hospedes/Edicao.jsx')) },
              {
                lazy: pagina(() => import('./components/ExigeAdmin.jsx')),
                children: [
                  {
                    path: 'acomodacoes',
                    lazy: pagina(() => import('./pages/painel/acomodacoes/Lista.jsx')),
                  },
                  {
                    path: 'acomodacoes/nova',
                    lazy: pagina(() => import('./pages/painel/acomodacoes/Nova.jsx')),
                  },
                  {
                    path: 'acomodacoes/:id',
                    lazy: pagina(() => import('./pages/painel/acomodacoes/Edicao.jsx')),
                  },
                  {
                    path: 'funcionarios',
                    lazy: pagina(() => import('./pages/painel/funcionarios/Lista.jsx')),
                  },
                  {
                    path: 'funcionarios/novo',
                    lazy: pagina(() => import('./pages/painel/funcionarios/Novo.jsx')),
                  },
                  {
                    path: 'funcionarios/:id',
                    lazy: pagina(() => import('./pages/painel/funcionarios/Edicao.jsx')),
                  },
                ],
              },
            ],
          },
        ],
      },
    ],
  },
]

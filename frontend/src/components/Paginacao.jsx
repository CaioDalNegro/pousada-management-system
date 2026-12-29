import { Link, useSearchParams } from 'react-router'

import estilos from './Paginacao.module.css'

/**
 * Navegação entre páginas pelo parâmetro "pagina" do endereço, mantendo os demais filtros.
 *
 * @param pagina página atual, começando em 1
 */
export default function Paginacao({ pagina, totalPaginas }) {
  const [parametros] = useSearchParams()

  if (totalPaginas <= 1) {
    return null
  }

  function enderecoDa(numero) {
    const novos = new URLSearchParams(parametros)
    novos.set('pagina', numero)
    return `?${novos}`
  }

  return (
    <nav className={estilos.paginacao} aria-label="Páginas">
      {pagina > 1 && <Link to={enderecoDa(pagina - 1)}>Anterior</Link>}
      <span>
        Página {pagina} de {totalPaginas}
      </span>
      {pagina < totalPaginas && <Link to={enderecoDa(pagina + 1)}>Próxima</Link>}
    </nav>
  )
}

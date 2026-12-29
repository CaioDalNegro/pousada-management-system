import { Outlet } from 'react-router'

import { useSessao } from '../contexts/SessaoContext.js'

/** Evita mostrar telas que não funcionariam. Quem de fato protege os dados é a API. */
export default function ExigeAdmin() {
  const { funcionario } = useSessao()

  if (funcionario.perfil !== 'ADMIN') {
    return (
      <div className="aviso">
        <h1>Acesso restrito</h1>
        <p>Somente administradores podem abrir esta página.</p>
      </div>
    )
  }
  return <Outlet />
}

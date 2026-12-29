import { useEffect, useState } from 'react'
import { useLocation, useNavigate } from 'react-router'

/**
 * Mensagem deixada pela página anterior, como em navigate(caminho, { state: { aviso } }).
 * É retirada do histórico para não reaparecer ao recarregar a página.
 */
export function useAviso() {
  const { state, pathname, search } = useLocation()
  const navigate = useNavigate()
  const [aviso] = useState(state?.aviso)

  useEffect(() => {
    if (state?.aviso) {
      navigate(pathname + search, { replace: true, state: null })
    }
  }, [state, pathname, search, navigate])

  return aviso
}

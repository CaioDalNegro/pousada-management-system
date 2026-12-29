import { useCallback, useEffect, useState } from 'react'

const CARREGANDO = { dados: null, erro: null, carregando: true }

/**
 * Busca dados ao abrir a tela e controla os estados de carregamento e erro.
 *
 * @param {(signal: AbortSignal) => Promise<any>} consultar deve ser estável entre renderizações:
 *   uma função de services/ ou o resultado de useCallback. Se mudar, a busca é refeita.
 */
export function useConsulta(consultar) {
  const [estado, setEstado] = useState(CARREGANDO)
  const [tentativa, setTentativa] = useState(0)

  useEffect(() => {
    const controle = new AbortController()
    // Uma resposta que chega depois de a tela fechar é descartada.
    const concluir = (novoEstado) => {
      if (!controle.signal.aborted) {
        setEstado({ ...CARREGANDO, carregando: false, ...novoEstado })
      }
    }

    consultar(controle.signal).then(
      (dados) => concluir({ dados }),
      (erro) => concluir({ erro }),
    )
    return () => controle.abort()
  }, [consultar, tentativa])

  const recarregar = useCallback(() => {
    setEstado(CARREGANDO)
    setTentativa((atual) => atual + 1)
  }, [])

  return { ...estado, recarregar }
}

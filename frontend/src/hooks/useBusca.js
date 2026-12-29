import { useMemo } from 'react'
import { useSearchParams } from 'react-router'

import { dataValida } from '../utils/datas.js'

// A lista muda no lugar, sem levar a pessoa de volta ao topo.
const OPCOES = { preventScrollReset: true }

/**
 * Guarda a busca no endereço da página, para que ela possa ser compartilhada e
 * resista ao recarregar e ao botão voltar.
 */
export function useBusca() {
  const [parametros, setParametros] = useSearchParams()
  const entrada = parametros.get('entrada')
  const saida = parametros.get('saida')
  const hospedes = parametros.get('hospedes')

  // Um endereço alterado à mão com valores inválidos equivale a não ter buscado.
  const busca = useMemo(() => {
    const valida = dataValida(entrada) && dataValida(saida) && /^[1-9]\d?$/.test(hospedes ?? '')
    return valida ? { entrada, saida, hospedes: Number(hospedes) } : null
  }, [entrada, saida, hospedes])

  return {
    busca,
    buscar: (novaBusca) => setParametros(novaBusca, OPCOES),
    limpar: () => setParametros({}, OPCOES),
  }
}

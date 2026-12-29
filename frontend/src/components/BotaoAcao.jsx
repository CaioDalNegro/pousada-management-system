import { useState } from 'react'

import estilos from './BotaoAcao.module.css'

/**
 * Botão que pede confirmação antes de executar e mostra a recusa da API, se houver.
 *
 * @param executar função de services/ que devolve o registro atualizado
 * @param aoAtualizar recebe esse registro
 */
export default function BotaoAcao({ titulo, pergunta, executar, aoAtualizar }) {
  const [erro, setErro] = useState(null)
  const [enviando, setEnviando] = useState(false)

  async function aoClicar() {
    if (!window.confirm(pergunta)) {
      return
    }
    setErro(null)
    setEnviando(true)
    try {
      aoAtualizar(await executar())
    } catch (falha) {
      setErro(falha)
    } finally {
      setEnviando(false)
    }
  }

  return (
    <div className={estilos.acao}>
      {erro && (
        <p className="erro" role="alert">
          {erro.message}
        </p>
      )}
      <button type="button" className="botao" disabled={enviando} onClick={aoClicar}>
        {titulo}
      </button>
    </div>
  )
}

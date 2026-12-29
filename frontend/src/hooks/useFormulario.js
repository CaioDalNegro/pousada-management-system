import { useState } from 'react'

/**
 * Controla os valores, o envio e os erros de um formulário.
 *
 * @param {Record<string, string>} iniciais valor inicial de cada campo
 * @param {(valores: Record<string, string>) => Promise<void>} salvar
 */
export function useFormulario(iniciais, salvar) {
  const [valores, setValores] = useState(iniciais)
  const [erro, setErro] = useState(null)
  const [enviando, setEnviando] = useState(false)

  /** Propriedades para o componente Campo. O nome é o mesmo usado pela API. */
  function campo(nome) {
    return {
      name: nome,
      value: valores[nome],
      onChange: (evento) => {
        const { value } = evento.target
        setValores((atuais) => ({ ...atuais, [nome]: value }))
      },
      erro: erro?.campos?.[nome],
    }
  }

  async function enviar(evento) {
    evento.preventDefault()
    setErro(null)
    setEnviando(true)
    try {
      await salvar(valores)
    } catch (falha) {
      setErro(falha)
    } finally {
      setEnviando(false)
    }
  }

  return { campo, enviar, enviando, erro }
}

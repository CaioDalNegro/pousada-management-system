import { useId } from 'react'

/**
 * Campo de formulário com rótulo, ajuda e mensagem de erro.
 *
 * @param como elemento usado: 'input', 'select' ou 'textarea'. As demais propriedades vão para ele.
 */
export default function Campo({ rotulo, ajuda, erro, como: Elemento = 'input', ...propriedades }) {
  const id = useId()
  const idAjuda = `${id}-ajuda`
  const idErro = `${id}-erro`
  const descricao = [ajuda && idAjuda, erro && idErro].filter(Boolean).join(' ')

  return (
    <div className="campo">
      <label htmlFor={id}>{rotulo}</label>
      <Elemento
        id={id}
        aria-invalid={erro ? true : undefined}
        aria-describedby={descricao || undefined}
        {...propriedades}
      />
      {ajuda && <small id={idAjuda}>{ajuda}</small>}
      {erro && (
        <small id={idErro} className="erro">
          {erro}
        </small>
      )}
    </div>
  )
}

import { Link, useLocation, useNavigate } from 'react-router'

import Campo from '../../../components/Campo.jsx'
import { useFormulario } from '../../../hooks/useFormulario.js'
import estilos from '../../../styles/formulario.module.css'
import { formatarDocumento } from '../../../utils/formatos.js'

const LISTA = '/painel/hospedes'
const NOVO = { nome: '', documento: '', telefone: '', email: '' }

/**
 * @param hospede dados atuais, ou undefined no cadastro
 * @param salvar função de services/ que recebe os dados no formato da API
 */
export default function Formulario({ hospede, salvar }) {
  const navigate = useNavigate()
  // Endereço da reserva em andamento, quando o cadastro foi aberto a partir dela.
  const voltarPara = useLocation().state?.voltarPara
  const { campo, enviar, enviando, erro } = useFormulario(
    hospede ? paraFormulario(hospede) : NOVO,
    async (valores) => {
      const { id, nome } = await salvar({ ...valores, email: valores.email.trim() || null })
      if (voltarPara) {
        navigate(`${voltarPara}&hospede=${id}`)
        return
      }
      navigate(LISTA, { state: { aviso: `${nome}: dados salvos.` } })
    },
  )

  // autoComplete desligado: o navegador sugeriria os dados de quem trabalha na recepção.
  return (
    <form className={estilos.formulario} autoComplete="off" onSubmit={enviar}>
      <Campo rotulo="Nome completo" required maxLength={120} {...campo('nome')} />
      <div className={estilos.linha}>
        <Campo
          rotulo="Documento"
          ajuda="CPF ou passaporte, com ou sem pontuação."
          required
          {...campo('documento')}
        />
        <Campo rotulo="Telefone" type="tel" required maxLength={20} {...campo('telefone')} />
      </div>
      <Campo rotulo="E-mail (opcional)" type="email" maxLength={160} {...campo('email')} />
      {erro && (
        <p className="erro" role="alert">
          {erro.message}
        </p>
      )}
      <div className={estilos.acoes}>
        <button type="submit" className="botao" disabled={enviando}>
          {enviando ? 'Salvando…' : 'Salvar'}
        </button>
        <Link to={voltarPara ?? LISTA}>Cancelar</Link>
      </div>
    </form>
  )
}

function paraFormulario({ nome, documento, telefone, email }) {
  return { nome, documento: formatarDocumento(documento), telefone, email: email ?? '' }
}

import { Link, useNavigate } from 'react-router'

import Campo from '../../../components/Campo.jsx'
import { perfis } from '../../../config/perfis.js'
import { useFormulario } from '../../../hooks/useFormulario.js'
import estilos from '../../../styles/formulario.module.css'
import CampoSenha from './CampoSenha.jsx'

const LISTA = '/painel/funcionarios'
// Começa pelo perfil com menos permissões.
const NOVO = { nome: '', email: '', perfil: 'RECEPCIONISTA', senha: '' }

/**
 * @param funcionario dados atuais, ou undefined no cadastro, que também pede a senha inicial
 * @param propriaConta se quem está editando é a própria pessoa
 * @param salvar função de services/ que recebe os dados no formato da API
 */
export default function Formulario({ funcionario, propriaConta = false, salvar }) {
  const navigate = useNavigate()
  const { campo, enviar, enviando, erro } = useFormulario(
    funcionario ? paraFormulario(funcionario) : NOVO,
    async (valores) => {
      const { nome } = await salvar(valores)
      navigate(LISTA, { state: { aviso: `${nome}: dados salvos.` } })
    },
  )

  // autoComplete desligado: o navegador sugeriria os dados do administrador.
  return (
    <form className={estilos.formulario} autoComplete="off" onSubmit={enviar}>
      <Campo rotulo="Nome completo" required maxLength={120} {...campo('nome')} />
      <Campo
        rotulo="E-mail"
        ajuda="Usado para entrar no painel."
        type="email"
        required
        maxLength={160}
        {...campo('email')}
      />
      <Campo
        rotulo="Perfil"
        ajuda={
          propriaConta
            ? 'Somente outro administrador pode mudar o seu perfil.'
            : 'A recepção cuida de reservas e hóspedes. O administrador também gerencia acomodações e funcionários.'
        }
        como="select"
        disabled={propriaConta}
        {...campo('perfil')}
      >
        {Object.entries(perfis).map(([valor, titulo]) => (
          <option key={valor} value={valor}>
            {titulo}
          </option>
        ))}
      </Campo>
      {!funcionario && <CampoSenha rotulo="Senha inicial" {...campo('senha')} />}
      {erro && (
        <p className="erro" role="alert">
          {erro.message}
        </p>
      )}
      <div className={estilos.acoes}>
        <button type="submit" className="botao" disabled={enviando}>
          {enviando ? 'Salvando…' : 'Salvar'}
        </button>
        <Link to={LISTA}>Cancelar</Link>
      </div>
    </form>
  )
}

function paraFormulario({ nome, email, perfil }) {
  return { nome, email, perfil }
}

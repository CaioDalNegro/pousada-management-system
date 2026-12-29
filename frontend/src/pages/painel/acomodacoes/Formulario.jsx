import { Link, useNavigate } from 'react-router'

import Campo from '../../../components/Campo.jsx'
import { situacoesAcomodacao } from '../../../config/situacoes.js'
import { useFormulario } from '../../../hooks/useFormulario.js'
import estilos from '../../../styles/formulario.module.css'
import { formatarHora } from '../../../utils/formatos.js'

const LISTA = '/painel/acomodacoes'

const NOVA = {
  nome: '',
  descricao: '',
  fotoUrl: '',
  capacidade: '2',
  valorDiaria: '',
  horarioCheckin: '14:00',
  horarioCheckout: '10:00',
  situacao: 'ATIVA',
}

/**
 * @param acomodacao dados atuais, ou undefined no cadastro
 * @param salvar função de services/ que recebe os dados no formato da API
 */
export default function Formulario({ acomodacao, salvar }) {
  const navigate = useNavigate()
  const { campo, enviar, enviando, erro } = useFormulario(
    acomodacao ? paraFormulario(acomodacao) : NOVA,
    async (valores) => {
      const { nome } = await salvar(paraApi(valores))
      navigate(LISTA, { state: { aviso: `${nome}: dados salvos.` } })
    },
  )

  return (
    <form className={estilos.formulario} onSubmit={enviar}>
      <Campo rotulo="Nome" required maxLength={80} {...campo('nome')} />
      <Campo rotulo="Descrição" como="textarea" rows={4} required {...campo('descricao')} />
      <Campo
        rotulo="Endereço da foto (opcional)"
        ajuda="Link completo da imagem, começando com https://"
        type="url"
        maxLength={500}
        {...campo('fotoUrl')}
      />
      <div className={estilos.linha}>
        <Campo rotulo="Máximo de hóspedes" type="number" min="1" required {...campo('capacidade')} />
        <Campo
          rotulo="Valor da diária (R$)"
          type="number"
          min="0.01"
          max="99999999.99"
          step="0.01"
          required
          {...campo('valorDiaria')}
        />
      </div>
      <div className={estilos.linha}>
        <Campo rotulo="Horário de entrada" type="time" required {...campo('horarioCheckin')} />
        <Campo rotulo="Horário de saída" type="time" required {...campo('horarioCheckout')} />
      </div>
      <Campo
        rotulo="Situação"
        ajuda="Somente as ativas aparecem no site e recebem novas reservas."
        como="select"
        {...campo('situacao')}
      >
        {Object.entries(situacoesAcomodacao).map(([valor, titulo]) => (
          <option key={valor} value={valor}>
            {titulo}
          </option>
        ))}
      </Campo>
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

/** Campos de formulário trabalham com texto. */
function paraFormulario(acomodacao) {
  return {
    nome: acomodacao.nome,
    descricao: acomodacao.descricao,
    fotoUrl: acomodacao.fotoUrl ?? '',
    capacidade: String(acomodacao.capacidade),
    valorDiaria: acomodacao.valorDiaria.toFixed(2),
    horarioCheckin: formatarHora(acomodacao.horarioCheckin),
    horarioCheckout: formatarHora(acomodacao.horarioCheckout),
    situacao: acomodacao.situacao,
  }
}

function paraApi(valores) {
  return {
    ...valores,
    fotoUrl: valores.fotoUrl.trim() || null,
    capacidade: Number(valores.capacidade),
    valorDiaria: Number(valores.valorDiaria),
  }
}

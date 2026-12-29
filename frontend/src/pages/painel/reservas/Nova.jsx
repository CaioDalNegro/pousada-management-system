import { useCallback } from 'react'
import { useNavigate, useSearchParams } from 'react-router'

import Campo from '../../../components/Campo.jsx'
import Carregando from '../../../components/Carregando.jsx'
import FormularioBusca from '../../../components/FormularioBusca.jsx'
import MensagemErro from '../../../components/MensagemErro.jsx'
import { useBusca } from '../../../hooks/useBusca.js'
import { useConsulta } from '../../../hooks/useConsulta.js'
import { useFormulario } from '../../../hooks/useFormulario.js'
import { listarDisponiveis } from '../../../services/acomodacoes.js'
import { criarReserva } from '../../../services/reservas.js'
import { contarNoites } from '../../../utils/datas.js'
import { contar, formatarMoeda } from '../../../utils/formatos.js'
import EscolhaHospede from './EscolhaHospede.jsx'
import estilos from './Nova.module.css'

/**
 * As escolhas ficam no endereço da página. Assim, é possível sair para cadastrar um hóspede
 * e voltar com as datas e a acomodação ainda preenchidas.
 */
export default function Nova() {
  const { busca } = useBusca()
  const [parametros, setParametros] = useSearchParams()
  const chave = busca ? Object.values(busca).join('_') : 'inicio'

  function aoBuscar(novaBusca) {
    const hospede = parametros.get('hospede')
    // A acomodação é descartada, pois pode não estar livre nas novas datas.
    setParametros({ ...novaBusca, ...(hospede && { hospede }) })
  }

  function escolher(nome, valor) {
    const novos = new URLSearchParams(parametros)
    if (valor) {
      novos.set(nome, valor)
    } else {
      novos.delete(nome)
    }
    setParametros(novos, { replace: true })
  }

  return (
    <div className={estilos.pagina}>
      <h1>Nova reserva</h1>
      <FormularioBusca key={`busca_${chave}`} inicial={busca} aoBuscar={aoBuscar} />
      {busca && (
        <Escolhas
          key={chave}
          busca={busca}
          acomodacaoId={parametros.get('acomodacao')}
          hospedeId={parametros.get('hospede')}
          escolher={escolher}
        />
      )}
    </div>
  )
}

function Escolhas({ busca, acomodacaoId, hospedeId, escolher }) {
  const consultar = useCallback((signal) => listarDisponiveis(busca, signal), [busca])
  const { dados: disponiveis, erro, carregando, recarregar } = useConsulta(consultar)

  if (carregando) {
    return <Carregando />
  }
  if (erro) {
    return <MensagemErro mensagem={erro.message} aoTentarNovamente={recarregar} />
  }
  if (disponiveis.length === 0) {
    return (
      <p className="aviso" role="status">
        Nenhuma acomodação livre para estas datas e quantidade de hóspedes.
      </p>
    )
  }

  const noites = contarNoites(busca.entrada, busca.saida)
  const acomodacao = disponiveis.find(({ id }) => String(id) === acomodacaoId)

  return (
    <>
      <fieldset className={estilos.opcoes}>
        <legend>Acomodação</legend>
        {disponiveis.map(({ id, nome, capacidade, valorDiaria }) => (
          <label key={id}>
            <input
              type="radio"
              name="acomodacao"
              checked={id === acomodacao?.id}
              onChange={() => escolher('acomodacao', id)}
            />
            <span>
              <strong>{nome}</strong>
              <small>
                Até {contar(capacidade, 'hóspede', 'hóspedes')}. {formatarMoeda(valorDiaria)} por noite,{' '}
                {formatarMoeda(valorDiaria * noites)} por {contar(noites, 'noite', 'noites')}
              </small>
            </span>
          </label>
        ))}
      </fieldset>
      <EscolhaHospede hospedeId={hospedeId} aoEscolher={(id) => escolher('hospede', id)} />
      {acomodacao && hospedeId ? (
        <Confirmacao
          busca={busca}
          acomodacaoId={acomodacao.id}
          hospedeId={Number(hospedeId)}
          total={acomodacao.valorDiaria * noites}
        />
      ) : (
        <p className={estilos.dica}>Escolha a acomodação e o hóspede para concluir.</p>
      )}
    </>
  )
}

function Confirmacao({ busca, acomodacaoId, hospedeId, total }) {
  const navigate = useNavigate()
  const { campo, enviar, enviando, erro } = useFormulario({ observacoes: '' }, async ({ observacoes }) => {
    const { id } = await criarReserva({
      acomodacaoId,
      hospedeId,
      dataEntrada: busca.entrada,
      dataSaida: busca.saida,
      quantidadeHospedes: busca.hospedes,
      observacoes: observacoes.trim() || null,
    })
    // Substitui no histórico, para que "voltar" não leve a uma reserva já feita.
    navigate(`/painel/reservas/${id}`, { replace: true, state: { aviso: 'Reserva criada.' } })
  })

  return (
    <form className={estilos.confirmacao} onSubmit={enviar}>
      <Campo
        rotulo="Observações (opcional)"
        como="textarea"
        rows={3}
        maxLength={1000}
        {...campo('observacoes')}
      />
      <p>
        Total: <strong>{formatarMoeda(total)}</strong>
      </p>
      {erro && (
        <p className="erro" role="alert">
          {erro.message}
        </p>
      )}
      <button type="submit" className="botao" disabled={enviando}>
        {enviando ? 'Criando…' : 'Criar reserva'}
      </button>
    </form>
  )
}

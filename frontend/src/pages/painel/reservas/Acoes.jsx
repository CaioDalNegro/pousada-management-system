import BotaoAcao from '../../../components/BotaoAcao.jsx'
import Campo from '../../../components/Campo.jsx'
import { useFormulario } from '../../../hooks/useFormulario.js'
import { cancelarReserva, fazerCheckin, fazerCheckout } from '../../../services/reservas.js'
import { hoje } from '../../../utils/datas.js'
import { formatarData } from '../../../utils/formatos.js'
import estilos from './Detalhes.module.css'

/** Mostra somente o que a etapa atual da reserva permite. Finalizadas e canceladas não mudam mais. */
export default function Acoes({ reserva, aoAtualizar }) {
  if (reserva.status === 'CONFIRMADA') {
    return (
      <>
        <Checkin reserva={reserva} aoAtualizar={aoAtualizar} />
        <Cancelamento reserva={reserva} aoAtualizar={aoAtualizar} />
      </>
    )
  }
  if (reserva.status === 'HOSPEDADA') {
    return <Checkout reserva={reserva} aoAtualizar={aoAtualizar} />
  }
  return null
}

function Checkin({ reserva, aoAtualizar }) {
  const { id, hospede, dataEntrada, dataSaida } = reserva

  if (hoje() < dataEntrada) {
    return <p className={estilos.dica}>O check-in poderá ser feito a partir de {formatarData(dataEntrada)}.</p>
  }
  if (hoje() >= dataSaida) {
    return (
      <p className={estilos.dica}>
        O período terminou sem check-in. Se o hóspede não compareceu, cancele a reserva.
      </p>
    )
  }
  return (
    <BotaoAcao
      titulo="Fazer check-in"
      pergunta={`Confirmar a chegada de ${hospede.nome}? Não será possível desfazer.`}
      executar={() => fazerCheckin(id)}
      aoAtualizar={aoAtualizar}
    />
  )
}

function Checkout({ reserva, aoAtualizar }) {
  const { id, hospede, dataSaida } = reserva
  const antecipado = hoje() < dataSaida

  return (
    <>
      {antecipado && (
        <p className={estilos.dica}>
          A saída está prevista para {formatarData(dataSaida)}. Se for antecipada, os dias restantes ficam
          livres, mas o total não muda.
        </p>
      )}
      <BotaoAcao
        titulo="Fazer check-out"
        pergunta={`Confirmar a saída${antecipado ? ' antecipada' : ''} de ${hospede.nome}? Não será possível desfazer.`}
        executar={() => fazerCheckout(id)}
        aoAtualizar={aoAtualizar}
      />
    </>
  )
}

function Cancelamento({ reserva, aoAtualizar }) {
  const { campo, enviar, enviando, erro } = useFormulario({ motivo: '' }, async ({ motivo }) => {
    aoAtualizar(await cancelarReserva(reserva.id, motivo))
  })

  // Fechado por padrão, para não disputar atenção com o check-in.
  return (
    <details className={estilos.cancelamento}>
      <summary>Cancelar reserva</summary>
      <form onSubmit={enviar}>
        <Campo
          rotulo="Motivo do cancelamento"
          ajuda="As datas voltam a ficar livres. Não será possível desfazer."
          required
          maxLength={255}
          {...campo('motivo')}
        />
        {erro && (
          <p className="erro" role="alert">
            {erro.message}
          </p>
        )}
        <button type="submit" className="botao" disabled={enviando}>
          Confirmar cancelamento
        </button>
      </form>
    </details>
  )
}

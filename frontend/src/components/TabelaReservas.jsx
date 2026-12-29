import { Link } from 'react-router'

import { statusReserva } from '../config/situacoes.js'
import { hoje } from '../utils/datas.js'
import { formatarData, formatarMoeda } from '../utils/formatos.js'

export default function TabelaReservas({ reservas }) {
  const dataAtual = hoje()

  return (
    <div className="tabela">
      <table>
        <thead>
          <tr>
            <th scope="col">Hóspede</th>
            <th scope="col">Acomodação</th>
            <th scope="col">Entrada</th>
            <th scope="col">Saída</th>
            <th scope="col">Status</th>
            <th scope="col" className="numero">
              Total
            </th>
          </tr>
        </thead>
        <tbody>
          {reservas.map(({ id, hospede, acomodacao, dataEntrada, dataSaida, status, valorTotal }) => (
            <tr key={id}>
              <td>
                <Link to={`/painel/reservas/${id}`}>{hospede.nome}</Link>
              </td>
              <td>{acomodacao.nome}</td>
              <td>
                {formatarData(dataEntrada)}
                {status === 'CONFIRMADA' && dataEntrada < dataAtual && <Atraso />}
              </td>
              <td>
                {formatarData(dataSaida)}
                {status === 'HOSPEDADA' && dataSaida < dataAtual && <Atraso />}
              </td>
              <td>{statusReserva[status]}</td>
              <td className="numero">{formatarMoeda(valorTotal)}</td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  )
}

function Atraso() {
  return <strong className="erro"> Atrasada</strong>
}

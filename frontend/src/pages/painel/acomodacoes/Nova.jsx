import { criarAcomodacao } from '../../../services/gestaoAcomodacoes.js'
import Formulario from './Formulario.jsx'

export default function Nova() {
  return (
    <>
      <h1>Nova acomodação</h1>
      <Formulario salvar={criarAcomodacao} />
    </>
  )
}

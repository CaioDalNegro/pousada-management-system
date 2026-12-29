import { criarHospede } from '../../../services/hospedes.js'
import Formulario from './Formulario.jsx'

export default function Novo() {
  return (
    <>
      <h1>Novo hóspede</h1>
      <Formulario salvar={criarHospede} />
    </>
  )
}

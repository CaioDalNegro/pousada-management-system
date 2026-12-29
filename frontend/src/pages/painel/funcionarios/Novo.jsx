import { criarFuncionario } from '../../../services/funcionarios.js'
import Formulario from './Formulario.jsx'

export default function Novo() {
  return (
    <>
      <h1>Novo funcionário</h1>
      <Formulario salvar={criarFuncionario} />
    </>
  )
}

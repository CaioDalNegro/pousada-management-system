import { Link } from 'react-router'

export default function NaoEncontrada() {
  return (
    <div className="aviso container">
      <h1>Página não encontrada</h1>
      <p>
        O endereço pode ter mudado. <Link to="/">Voltar ao início</Link>
      </p>
    </div>
  )
}

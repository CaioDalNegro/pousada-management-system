import { useSessao } from '../../contexts/SessaoContext.js'

/** Página inicial do painel. */
export default function Visao() {
  const { funcionario } = useSessao()

  return (
    <>
      <h1>Olá, {funcionario.nome.split(' ')[0]}</h1>
      <p className="aviso">As chegadas e saídas do dia aparecerão aqui.</p>
    </>
  )
}

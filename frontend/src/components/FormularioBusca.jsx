import { useState } from 'react'

import { hoje, somarDias } from '../utils/datas.js'
import estilos from './FormularioBusca.module.css'

/** @param inicial busca atual, ou null */
export default function FormularioBusca({ inicial, aoBuscar }) {
  const [entrada, setEntrada] = useState(inicial?.entrada ?? '')
  const [saida, setSaida] = useState(inicial?.saida ?? '')
  const [hospedes, setHospedes] = useState(String(inicial?.hospedes ?? 2))

  function mudarEntrada(evento) {
    const novaEntrada = evento.target.value
    setEntrada(novaEntrada)
    // Evita deixar a saída antes da entrada.
    if (novaEntrada && saida && saida <= novaEntrada) {
      setSaida(somarDias(novaEntrada, 1))
    }
  }

  function enviar(evento) {
    evento.preventDefault()
    aoBuscar({ entrada, saida, hospedes })
  }

  // O navegador confere os campos obrigatórios e os limites antes de enviar.
  return (
    <form className={estilos.formulario} onSubmit={enviar}>
      <label className="campo">
        Entrada
        <input type="date" required min={hoje()} value={entrada} onChange={mudarEntrada} />
      </label>
      <label className="campo">
        Saída
        <input
          type="date"
          required
          min={somarDias(entrada || hoje(), 1)}
          value={saida}
          onChange={(evento) => setSaida(evento.target.value)}
        />
      </label>
      <label className="campo">
        Hóspedes
        <input
          type="number"
          required
          min="1"
          max="99"
          value={hospedes}
          onChange={(evento) => setHospedes(evento.target.value)}
        />
      </label>
      <button type="submit" className="botao">
        Buscar
      </button>
    </form>
  )
}

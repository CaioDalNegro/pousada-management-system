import { useRef } from 'react'

import FormularioBusca from '../../components/FormularioBusca.jsx'
import ListaAcomodacoes from '../../components/ListaAcomodacoes.jsx'
import { site } from '../../config/site.js'
import { useBusca } from '../../hooks/useBusca.js'
import { contar, formatarData } from '../../utils/formatos.js'
import { linkWhatsapp } from '../../utils/whatsapp.js'
import estilos from './Inicio.module.css'

export default function Inicio() {
  const { busca, buscar, limpar } = useBusca()
  const tituloLista = useRef(null)
  // Uma nova key recria o componente, descartando o que era da busca anterior.
  const chave = busca ? Object.values(busca).join('_') : 'todas'

  function aoBuscar(novaBusca) {
    buscar(novaBusca)
    // Leva a tela e o leitor de tela até o resultado.
    tituloLista.current.focus()
  }

  return (
    <>
      <section className={estilos.apresentacao}>
        <div className="container">
          <h1>{site.chamada}</h1>
          <p>{site.descricao}</p>
        </div>
      </section>

      <div className={`container ${estilos.busca}`}>
        <FormularioBusca key={chave} inicial={busca} aoBuscar={aoBuscar} />
      </div>

      <section id="acomodacoes" className={`container ${estilos.secao}`}>
        <h2 ref={tituloLista} tabIndex={-1}>
          {busca ? 'Acomodações livres' : 'Acomodações'}
        </h2>
        {busca ? (
          <p className={estilos.resumo}>
            De {formatarData(busca.entrada)} a {formatarData(busca.saida)}, para{' '}
            {contar(busca.hospedes, 'hóspede', 'hóspedes')}.{' '}
            <button type="button" className={estilos.limpar} onClick={limpar}>
              Ver todas
            </button>
          </p>
        ) : (
          <p className={estilos.resumo}>Informe as datas acima para ver o que está livre.</p>
        )}
        <ListaAcomodacoes key={chave} busca={busca} />
      </section>

      <section id="sobre" className={estilos.faixa}>
        <div className={`container ${estilos.sobre}`}>
          <h2>Sobre a pousada</h2>
          <div>
            {site.sobre.map((paragrafo) => (
              <p key={paragrafo}>{paragrafo}</p>
            ))}
          </div>
        </div>
      </section>

      <section id="contato" className={`container ${estilos.secao}`}>
        <h2>Contato</h2>
        <dl className={estilos.contatos}>
          <div>
            <dt>WhatsApp</dt>
            <dd>
              <a
                href={linkWhatsapp('Olá! Gostaria de mais informações sobre a pousada.')}
                target="_blank"
                rel="noreferrer"
              >
                {site.whatsappExibido}
              </a>
            </dd>
          </div>
          <div>
            <dt>E-mail</dt>
            <dd>
              <a href={`mailto:${site.email}`}>{site.email}</a>
            </dd>
          </div>
          <div>
            <dt>Endereço</dt>
            <dd>{site.endereco}</dd>
          </div>
        </dl>
      </section>
    </>
  )
}

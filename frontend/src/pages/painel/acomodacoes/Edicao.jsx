import { Link, useParams } from 'react-router'

import Carregando from '../../../components/Carregando.jsx'
import MensagemErro from '../../../components/MensagemErro.jsx'
import { useConsulta } from '../../../hooks/useConsulta.js'
import { atualizarAcomodacao, listarTodas } from '../../../services/gestaoAcomodacoes.js'
import Formulario from './Formulario.jsx'

export default function Edicao() {
  const { id } = useParams()
  // A rota pública de detalhe só devolve as ativas, por isso a busca é na lista da equipe.
  const { dados: acomodacoes, erro, carregando, recarregar } = useConsulta(listarTodas)
  const acomodacao = acomodacoes?.find((item) => String(item.id) === id)

  return (
    <>
      <h1>Editar acomodação</h1>
      {carregando && <Carregando />}
      {erro && <MensagemErro mensagem={erro.message} aoTentarNovamente={recarregar} />}
      {acomodacoes && !acomodacao && (
        <p className="aviso">
          Acomodação não encontrada. <Link to="/painel/acomodacoes">Ver todas</Link>
        </p>
      )}
      {acomodacao && (
        <Formulario
          key={acomodacao.id}
          acomodacao={acomodacao}
          salvar={(dados) => atualizarAcomodacao(acomodacao.id, dados)}
        />
      )}
    </>
  )
}

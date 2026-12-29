import { useCallback } from 'react'
import { useParams } from 'react-router'

import Carregando from '../../../components/Carregando.jsx'
import MensagemErro from '../../../components/MensagemErro.jsx'
import { useConsulta } from '../../../hooks/useConsulta.js'
import { atualizarHospede, buscarHospede } from '../../../services/hospedes.js'
import Formulario from './Formulario.jsx'

export default function Edicao() {
  const { id } = useParams()
  const consultar = useCallback((signal) => buscarHospede(id, signal), [id])
  const { dados: hospede, erro, carregando, recarregar } = useConsulta(consultar)

  return (
    <>
      <h1>Editar hóspede</h1>
      {carregando && <Carregando />}
      {erro && <MensagemErro mensagem={erro.message} aoTentarNovamente={recarregar} />}
      {hospede && (
        <Formulario
          key={hospede.id}
          hospede={hospede}
          salvar={(dados) => atualizarHospede(hospede.id, dados)}
        />
      )}
    </>
  )
}

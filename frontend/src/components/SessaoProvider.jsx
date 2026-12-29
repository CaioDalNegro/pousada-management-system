import { useCallback, useEffect, useMemo, useState } from 'react'
import { Outlet } from 'react-router'

import { SessaoContext } from '../contexts/SessaoContext.js'
import { useConsulta } from '../hooks/useConsulta.js'
import * as sessao from '../services/sessao.js'
import Carregando from './Carregando.jsx'
import MensagemErro from './MensagemErro.jsx'

/** Descobre se há alguém conectado antes de mostrar qualquer página do painel. */
export default function SessaoProvider() {
  const { dados, erro, carregando, recarregar } = useConsulta(sessao.buscarFuncionario)
  // undefined: nada mudou desde a consulta inicial. null: a sessão terminou.
  const [alterado, setAlterado] = useState(undefined)
  const funcionario = alterado === undefined ? dados : alterado

  useEffect(() => sessao.aoExpirar(() => setAlterado(null)), [])

  const entrar = useCallback(async (email, senha) => {
    setAlterado(await sessao.entrar(email, senha))
  }, [])

  const sair = useCallback(async () => {
    await sessao.sair()
    setAlterado(null)
  }, [])

  const valor = useMemo(
    // atualizarConectado: para quando a pessoa edita os próprios dados.
    () => ({ funcionario, entrar, sair, atualizarConectado: setAlterado }),
    [funcionario, entrar, sair],
  )

  if (carregando || erro) {
    return (
      <main className="container">
        {carregando ? (
          <Carregando />
        ) : (
          <MensagemErro mensagem={erro.message} aoTentarNovamente={recarregar} />
        )}
      </main>
    )
  }
  return (
    <SessaoContext value={valor}>
      <Outlet />
    </SessaoContext>
  )
}

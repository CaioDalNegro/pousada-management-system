import { createContext, useContext } from 'react'

export const SessaoContext = createContext(null)

/** Dá acesso a { funcionario, entrar, sair, atualizarConectado } em qualquer página do painel. */
export function useSessao() {
  return useContext(SessaoContext)
}

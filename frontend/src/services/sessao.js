/*
 * Sessão da equipe.
 *
 * O token de acesso dura 15 minutos e fica só na memória desta página: nada é gravado em
 * localStorage, onde qualquer script conseguiria lê-lo. O que mantém a pessoa conectada é um
 * cookie que o navegador envia sozinho e que o JavaScript não enxerga.
 */
import { chamarApi, ErroApi } from './api.js'

let token = null
let donoDoToken = null
let renovacaoEmAndamento = null
const ouvintes = new Set()

/** Avisa quando a sessão acaba sem a pessoa ter pedido. Devolve a função que cancela o aviso. */
export function aoExpirar(ouvinte) {
  ouvintes.add(ouvinte)
  return () => ouvintes.delete(ouvinte)
}

/** Faz o login e devolve os dados do funcionário. */
export async function entrar(email, senha) {
  const login = await chamarApi('/auth/login', { metodo: 'POST', corpo: { email, senha } })
  guardar(login.token)
  return chamarComSessao('/auth/me')
}

export async function sair() {
  // Se falhar, a sessão continua aberta no servidor, então a tela também não pode sair.
  await chamarApi('/auth/logout', { metodo: 'POST' })
  guardar(null)
}

/** Funcionário conectado, ou null se for preciso fazer login. */
export async function buscarFuncionario() {
  try {
    return await chamarComSessao('/auth/me')
  } catch (erro) {
    if (erro.status === 401) {
      return null
    }
    throw erro
  }
}

/** Troca a própria senha. Esta sessão continua, e a API encerra as dos outros navegadores. */
export function trocarSenha(senhaAtual, novaSenha) {
  return chamarComSessao('/auth/senha', { metodo: 'PUT', corpo: { senhaAtual, novaSenha } })
}

/** Como chamarApi, mas identificada. Renova o token quando ele falta ou expira. */
export async function chamarComSessao(caminho, opcoes) {
  if (!token) {
    await renovar()
  }
  try {
    return await chamarApi(caminho, { ...opcoes, token })
  } catch (erro) {
    if (erro.status !== 401) {
      throw erro
    }
  }
  // Um 401 significa que a API não executou nada, então repetir é seguro até para cadastros.
  await renovar()
  return chamarApi(caminho, { ...opcoes, token })
}

/** Chamadas simultâneas aproveitam a mesma renovação. */
function renovar() {
  renovacaoEmAndamento ??= pedirNovoToken().finally(() => {
    renovacaoEmAndamento = null
  })
  return renovacaoEmAndamento
}

async function pedirNovoToken() {
  try {
    const { token: novoToken } = await chamarApi('/auth/renovacao', { metodo: 'POST' })
    // O cookie é o mesmo em todas as abas. Se outra pessoa entrou em outra aba, esta não pode
    // continuar com a tela de uma e as permissões da outra.
    if (donoDoToken && lerDono(novoToken) !== donoDoToken) {
      throw new ErroApi('Outra pessoa entrou neste navegador. Faça login novamente.', 401)
    }
    guardar(novoToken)
  } catch (erro) {
    // Uma falha de conexão não encerra a sessão.
    if (erro.status === 401) {
      guardar(null)
      ouvintes.forEach((avisar) => avisar())
    }
    throw erro
  }
}

function guardar(novoToken) {
  token = novoToken
  donoDoToken = novoToken && lerDono(novoToken)
}

/** Lê o id do funcionário no token, que é legível, embora só a API possa gerá-lo. */
function lerDono(jwt) {
  const conteudo = jwt.split('.')[1].replaceAll('-', '+').replaceAll('_', '/')
  return JSON.parse(atob(conteudo)).sub
}

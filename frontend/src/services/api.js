/** Falha em uma chamada à API, com a mensagem pronta para exibir ao usuário. */
export class ErroApi extends Error {
  /**
   * @param {string} mensagem
   * @param {number} status código HTTP, ou 0 se não houve resposta
   * @param {Record<string, string>} campos mensagem de cada campo inválido do formulário
   */
  constructor(mensagem, status = 0, campos = {}) {
    super(mensagem)
    this.name = 'ErroApi'
    this.status = status
    this.campos = campos
  }
}

const ERRO_GENERICO = 'Não foi possível concluir a operação. Tente novamente mais tarde.'

/**
 * Ponto único de comunicação com o back-end.
 *
 * @param {string} caminho rota sem o prefixo /api, como "/acomodacoes"
 * @param {{ metodo?: string, corpo?: object, parametros?: object, token?: string, signal?: AbortSignal }} opcoes
 */
export async function chamarApi(caminho, { metodo = 'GET', corpo, parametros, token, signal } = {}) {
  let resposta
  try {
    resposta = await fetch(`/api${caminho}${montarConsulta(parametros)}`, {
      method: metodo,
      headers: {
        ...(corpo && { 'Content-Type': 'application/json' }),
        ...(token && { Authorization: `Bearer ${token}` }),
      },
      body: corpo ? JSON.stringify(corpo) : undefined,
      signal,
    })
  } catch {
    throw new ErroApi('Sem conexão com o servidor. Verifique sua internet e tente novamente.')
  }

  const dados = await lerJson(resposta)
  if (!resposta.ok) {
    throw new ErroApi(dados?.detail ?? ERRO_GENERICO, resposta.status, dados?.erros)
  }
  return dados
}

/** Ignora os filtros não preenchidos. */
function montarConsulta(parametros = {}) {
  const preenchidos = Object.entries(parametros).filter(
    ([, valor]) => valor !== undefined && valor !== null && valor !== '',
  )
  return preenchidos.length > 0 ? `?${new URLSearchParams(preenchidos)}` : ''
}

/** Respostas sem corpo (204) ou fora do formato, como a de um proxy, viram null. */
async function lerJson(resposta) {
  try {
    return await resposta.json()
  } catch {
    return null
  }
}

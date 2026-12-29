import MensagemErro from '../components/MensagemErro.jsx'

/** Exibida quando uma página falha ao carregar, no lugar de uma tela em branco. */
export default function ErroInesperado() {
  return (
    <main className="container">
      <MensagemErro
        mensagem="Algo deu errado ao abrir esta página."
        aoTentarNovamente={() => window.location.reload()}
      />
    </main>
  )
}

/** Mostra a falha e, se possível, permite tentar de novo. */
export default function MensagemErro({ mensagem, aoTentarNovamente }) {
  return (
    <div className="aviso" role="alert">
      <p>{mensagem}</p>
      {aoTentarNovamente && (
        <button type="button" className="botao" onClick={aoTentarNovamente}>
          Tentar novamente
        </button>
      )}
    </div>
  )
}

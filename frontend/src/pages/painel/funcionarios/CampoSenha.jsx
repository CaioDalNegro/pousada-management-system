import Campo from '../../../components/Campo.jsx'

/**
 * Senha definida pelo administrador para outra pessoa. Fica visível porque ele precisa
 * entregá-la, e para o navegador não a confundir com a senha do próprio administrador.
 */
export default function CampoSenha(propriedades) {
  return (
    <Campo
      ajuda="De 8 a 72 caracteres. Entregue à pessoa e peça que ela troque em “Alterar senha”."
      autoComplete="off"
      autoCapitalize="none"
      spellCheck={false}
      required
      minLength={8}
      maxLength={72}
      {...propriedades}
    />
  )
}

/** Itens do menu do painel. "soAdmin" segue as permissões da API. */
export const menuPainel = [
  { caminho: '/painel', titulo: 'Início' },
  { caminho: '/painel/reservas', titulo: 'Reservas' },
  { caminho: '/painel/hospedes', titulo: 'Hóspedes' },
  { caminho: '/painel/acomodacoes', titulo: 'Acomodações', soAdmin: true },
  { caminho: '/painel/funcionarios', titulo: 'Funcionários', soAdmin: true },
]

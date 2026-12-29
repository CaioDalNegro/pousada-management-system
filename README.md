# SGP - Sistema Gerenciador de Pousada

Sistema para pousadas com uma landing page de acomodações e um painel interno para a equipe.

> Em desenvolvimento. A API já tem login, funcionários, acomodações, hóspedes e reservas.
> A landing page está pronta, com dados provisórios. O painel tem login,
> reservas, hóspedes, acomodações e funcionários.

## Tecnologias

Java 25, Spring Boot 4, Spring Security (JWT), PostgreSQL 17, Flyway, Maven e Testcontainers.
No front-end: React 19 com JavaScript, React Router, Vite e Vitest.
Para publicação: Docker Compose e Caddy.

## Como executar

Pré-requisitos: JDK 25, Node.js 22.12 ou superior e Docker em execução.

1. Copie `.env.example` para `.env` e defina a senha do banco e os dados do primeiro administrador.
   Em `JWT_SECRET`, use um texto aleatório com pelo menos 32 caracteres.
   O administrador é criado ao iniciar a API, somente se ainda não existir nenhum.
2. Na raiz do projeto, inicie o banco:

   ```bash
   docker compose up -d
   ```

3. Inicie a API:

   ```bash
   cd backend
   ./mvnw spring-boot:run
   ```

   No Windows, use `.\mvnw.cmd spring-boot:run`.

4. Acesse <http://localhost:8080/actuator/health>. A resposta deve conter `"status":"UP"`.

5. Em outro terminal, inicie o front-end:

   ```bash
   cd frontend
   npm install
   npm run dev
   ```

   O site abre em <http://localhost:5173> e o painel em <http://localhost:5173/painel>.
   As chamadas a `/api` são encaminhadas para a API na porta 8080.

## Publicação

O `docker-compose.prod.yml` executa o sistema completo com HTTPS: site, API e banco.
O passo a passo está em [docs/publicacao.md](docs/publicacao.md).

## API

| Rota | Acesso | Descrição |
|---|---|---|
| `POST /api/auth/login` | Público | Recebe `email` e `senha` e devolve um token válido por 15 minutos |
| `POST /api/auth/renovacao` | Cookie da sessão | Devolve um novo token, por até 12 horas após o login |
| `POST /api/auth/logout` | Cookie da sessão | Encerra a sessão |
| `GET /api/auth/me` | Equipe | Dados do funcionário logado |
| `PUT /api/auth/senha` | Equipe | Troca a própria senha. Exige `senhaAtual` e `novaSenha` |
| `GET /api/funcionarios` | Administrador | Lista os funcionários |
| `GET /api/funcionarios/{id}` | Administrador | Mostra um funcionário |
| `POST /api/funcionarios` | Administrador | Cadastra um funcionário |
| `PUT /api/funcionarios/{id}` | Administrador | Edita nome, e-mail e perfil |
| `PUT /api/funcionarios/{id}/senha` | Administrador | Redefine a senha de um funcionário |
| `POST /api/funcionarios/{id}/desativacao` | Administrador | Bloqueia o acesso |
| `POST /api/funcionarios/{id}/ativacao` | Administrador | Libera o acesso |
| `GET /api/acomodacoes` | Público | Lista as acomodações ativas |
| `GET /api/acomodacoes/{id}` | Público | Mostra uma acomodação ativa |
| `GET /api/acomodacoes/disponiveis` | Público | Acomodações livres. Recebe `entrada`, `saida` e, se quiser, `hospedes` |
| `GET /api/painel/acomodacoes` | Equipe | Lista todas as acomodações |
| `POST /api/acomodacoes` | Administrador | Cadastra uma acomodação |
| `PUT /api/acomodacoes/{id}` | Administrador | Edita uma acomodação |
| `DELETE /api/acomodacoes/{id}` | Administrador | Desativa uma acomodação, sem apagar o registro |
| `GET /api/hospedes` | Equipe | Lista os hóspedes. Aceita `busca`, `pagina` e `tamanho` |
| `GET /api/hospedes/{id}` | Equipe | Mostra um hóspede |
| `POST /api/hospedes` | Equipe | Cadastra um hóspede |
| `PUT /api/hospedes/{id}` | Equipe | Edita um hóspede |
| `GET /api/reservas` | Equipe | Lista as reservas. Aceita `status`, `de`, `ate`, `pagina` e `tamanho` |
| `GET /api/reservas/{id}` | Equipe | Mostra uma reserva |
| `POST /api/reservas` | Equipe | Cria uma reserva |
| `POST /api/reservas/{id}/checkin` | Equipe | Registra a chegada |
| `POST /api/reservas/{id}/checkout` | Equipe | Registra a saída |
| `POST /api/reservas/{id}/cancelamento` | Equipe | Cancela a reserva. Exige `motivo` |

Após 5 tentativas de login sem sucesso para o mesmo e-mail, a API responde 429 e informa quanto esperar, até 15 minutos.
Os limites ficam em `app.limite-login`, no `application.yml`.

As datas usam o formato `AAAA-MM-DD`. As rotas que não são públicas exigem o cabeçalho `Authorization: Bearer <token>`.

## Testes

Os testes do back-end usam um PostgreSQL temporário, por isso o Docker precisa estar em execução.

```bash
cd backend
./mvnw test
```

```bash
cd frontend
npm run lint
npm test
```

## Origem

Reconstrução individual inspirada no
[SGP original](https://github.com/SENAISP-Unid601-Projetos/SGP-sistema-gerenciador-pousada),
projeto acadêmico desenvolvido em equipe no SENAI.

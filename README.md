# SGP - Sistema Gerenciador de Pousada

Sistema para pousadas com uma landing page de acomodações e um painel interno para a equipe.

> Em desenvolvimento. A API já tem login, acomodações e hóspedes. Reservas, landing page e painel
> ainda não foram implementados.

## Tecnologias

Java 25, Spring Boot 4, Spring Security (JWT), PostgreSQL 17, Flyway, Maven e Testcontainers.

## Como executar

Pré-requisitos: JDK 25 e Docker em execução.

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

## API

| Rota | Acesso | Descrição |
|---|---|---|
| `POST /api/auth/login` | Público | Recebe `email` e `senha` e devolve um token válido por 15 minutos |
| `GET /api/auth/me` | Equipe | Dados do funcionário logado |
| `GET /api/acomodacoes` | Público | Lista as acomodações ativas |
| `GET /api/acomodacoes/{id}` | Público | Mostra uma acomodação ativa |
| `GET /api/painel/acomodacoes` | Equipe | Lista todas as acomodações |
| `POST /api/acomodacoes` | Administrador | Cadastra uma acomodação |
| `PUT /api/acomodacoes/{id}` | Administrador | Edita uma acomodação |
| `DELETE /api/acomodacoes/{id}` | Administrador | Desativa uma acomodação, sem apagar o registro |
| `GET /api/hospedes` | Equipe | Lista os hóspedes. Aceita `busca`, `pagina` e `tamanho` |
| `GET /api/hospedes/{id}` | Equipe | Mostra um hóspede |
| `POST /api/hospedes` | Equipe | Cadastra um hóspede |
| `PUT /api/hospedes/{id}` | Equipe | Edita um hóspede |

As rotas que não são públicas exigem o cabeçalho `Authorization: Bearer <token>`.

## Testes

Os testes usam um PostgreSQL temporário, por isso o Docker precisa estar em execução.

```bash
cd backend
./mvnw test
```

## Origem

Reconstrução individual inspirada no
[SGP original](https://github.com/SENAISP-Unid601-Projetos/SGP-sistema-gerenciador-pousada),
projeto acadêmico desenvolvido em equipe no SENAI.

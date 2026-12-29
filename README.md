# SGP - Sistema Gerenciador de Pousada

Sistema para pousadas com uma landing page de acomodações e um painel interno para a equipe.

> Em desenvolvimento. No momento, o projeto contém apenas a base do back-end.

## Tecnologias

Java 25, Spring Boot 4, PostgreSQL 17, Flyway, Maven e Testcontainers.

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

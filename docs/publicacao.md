# Publicação

O `docker-compose.prod.yml` sobe três serviços:

| Serviço | Função | Acessível pela internet |
|---|---|---|
| `site` | Caddy: entrega o site e o painel, repassa `/api` e cuida do HTTPS | Sim, portas 80 e 443 |
| `api` | API em Java | Não |
| `banco` | PostgreSQL, com dados em um volume próprio | Não |

É separado do ambiente de desenvolvimento: outro banco, outros volumes e outras senhas.

## Configuração

Copie o modelo e preencha **a cópia**. O modelo vai para o GitHub; a cópia é ignorada pelo Git.

```bash
cp .env.producao.example .env.producao
```

Gere um valor diferente para `DB_PASSWORD` e outro para `JWT_SECRET`:

```bash
openssl rand -hex 32
```

No Windows, execute esse comando no Git Bash.

Defina `DB_PASSWORD` antes de subir pela primeira vez: o banco só lê a senha ao ser criado.
Mudar depois, só no arquivo, impede a API de conectar.

## Testar no próprio computador

1. Em `.env.producao`, use `DOMINIO=localhost`.
2. Suba o sistema. A primeira vez leva alguns minutos:

   ```bash
   docker compose --env-file .env.producao -f docker-compose.prod.yml up -d --build --wait
   ```

3. Abra <https://localhost>. O navegador avisa que o certificado não é confiável, o que é esperado:
   em `localhost`, ele é gerado pelo próprio Caddy. Avance mesmo assim.

Para desligar, mantendo os dados:

```bash
docker compose --env-file .env.producao -f docker-compose.prod.yml down
```

> Acrescentar `-v` ao `down` **apaga o banco** e os certificados.

## Publicar em um servidor

É preciso um servidor Linux com Docker, um domínio e as portas 80 e 443 liberadas no firewall.
Recomendado: 2 GB de memória.

1. No provedor do domínio, crie um registro `A` apontando para o IP do servidor. Espere valer.
2. No servidor, clone o repositório e crie o `.env.producao` com o domínio real, sem `https://`.
   Proteja o arquivo com `chmod 600 .env.producao`.
3. Suba com o mesmo comando do teste. O Caddy obtém o certificado sozinho.
4. Entre no painel, troque a senha em **Alterar senha** e apague o valor de `ADMIN_SENHA` do arquivo.

Antes de divulgar o endereço, troque os dados provisórios de `frontend/src/config/site.js`.

O limite de tentativas de login depende do IP de cada visitante. Se houver outro serviço na frente do
Caddy, como a Cloudflare, configure `trusted_proxies` no `Caddyfile`. Sem isso, muitos visitantes
apareceriam com o mesmo IP.

## Atualizar

Rode os testes no seu computador antes, porque a geração das imagens não os executa. No servidor:

```bash
git pull
docker compose --env-file .env.producao -f docker-compose.prod.yml up -d --build --wait
```

As migrações do banco rodam ao iniciar a API. Faça um backup antes.

## Backup

Execute no servidor Linux. No PowerShell do Windows, o `>` corrompe o arquivo.

```bash
docker compose --env-file .env.producao -f docker-compose.prod.yml exec -T banco \
  pg_dump -U pousada -Fc pousada > "pousada-$(date +%F).dump"
```

O arquivo contém dados pessoais dos hóspedes. Guarde uma cópia protegida **fora do servidor**.

Para restaurar, **substituindo todos os dados atuais**:

```bash
docker compose --env-file .env.producao -f docker-compose.prod.yml stop api
docker compose --env-file .env.producao -f docker-compose.prod.yml exec -T banco \
  pg_restore -U pousada -d pousada --clean --if-exists --single-transaction < pousada-AAAA-MM-DD.dump
docker compose --env-file .env.producao -f docker-compose.prod.yml start api
```

## Problemas comuns

Veja o que cada serviço registrou:

```bash
docker compose --env-file .env.producao -f docker-compose.prod.yml logs --tail 50 api site
```

- **"port is already allocated"**: outro programa usa a porta 80 ou 443.
- **Certificado não emitido**: o domínio ainda não aponta para o servidor, ou as portas estão fechadas.
- **"password authentication failed"**: `DB_PASSWORD` mudou depois de o banco ser criado.

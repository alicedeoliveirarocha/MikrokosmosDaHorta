# Mikrokosmos Cardápio

Cardápio digital de restaurante temático (K-pop e cinema). Projeto com três partes:

- **Banco de dados:** MySQL (`restaurante`)
- **API:** Spring Boot (pasta `backend/api`), porta 8080
- **Tela:** Angular (pasta `restaurante-app`), porta 4200

## O que o sistema faz

- Lista os pratos com nome, descrição, preço e categoria
- Filtra por categoria
- Cadastra um novo prato (com validação: preço maior que zero e categoria existente)
- Apaga um prato

## Requisitos

- Java 17 ou superior
- Maven (ou o `mvnw` que já vem na pasta da API)
- Node.js e npm
- MySQL em execução na porta 3306

## Como rodar

### 1. Banco de dados

Crie o banco `restaurante` e execute os scripts SQL da pasta `backend/api/sql`
(estrutura das tabelas e dados iniciais).

### 2. API (terminal 1)

A senha do MySQL NÃO fica no código. Ela é lida da variável de ambiente `DB_PASSWORD`.

```powershell
cd backend\api
$env:DB_PASSWORD='SUA_SENHA_DO_MYSQL'
mvn spring-boot:run
```

Aguarde a mensagem `Started ApiApplication`.

Teste rápido: `curl.exe http://localhost:8080/api/produtos`

### 3. Tela (terminal 2)

```powershell
cd restaurante-app
npm install
npx ng serve --proxy-config proxy.conf.json
```

Abra http://localhost:4200

O arquivo `proxy.conf.json` encaminha as chamadas `/api` para a API em `localhost:8080`,
por isso não é necessário configurar CORS.

## Endpoints

| Método | Rota | Descrição |
|--------|------|-----------|
| GET | `/api/produtos` | Lista os pratos |
| POST | `/api/produtos` | Cria um prato |
| DELETE | `/api/produtos/{id}` | Apaga um prato |
| GET | `/api/saude` | Verifica se a API está no ar |

Exemplo de corpo para criar um prato:

```json
{ "nome": "Ramen de teste", "descricao": "Descrição", "preco": 30, "categoriaId": 1 }
```

## Autoria

Alice de Oliveira Rocha e Giovanna — ADS, UNASP SP.

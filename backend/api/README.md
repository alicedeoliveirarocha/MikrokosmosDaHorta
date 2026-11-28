# Mikrokosmos API (Spring Boot)

API REST do cardápio. Java 17+, Spring Boot 3.5, Spring Data JPA, MySQL.

## Rodar
```powershell
$env:DB_PASSWORD="sua_senha_do_mysql"
mvn spring-boot:run
```
Variáveis: `DB_URL`, `DB_USER`, `DB_PASSWORD` (obrigatória), `CORS_ORIGINS`, `PORT`.

## Rotas
| Método | Rota | Ação |
|---|---|---|
| GET | /api/saude | verificação de funcionamento |
| GET | /api/categorias | lista categorias |
| GET | /api/produtos | lista (opcional: ?busca=ramen ou ?categoriaId=1) |
| GET | /api/produtos/{id} | busca um |
| POST | /api/produtos | cria |
| PUT | /api/produtos/{id} | atualiza |
| DELETE | /api/produtos/{id} | remove |

Corpo do POST/PUT:
```json
{"nome":"Combo Teste","descricao":"Exemplo","preco":25.90,"disponivel":true,"categoriaId":1}
```

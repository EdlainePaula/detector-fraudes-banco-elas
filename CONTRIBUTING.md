# 🤝 Como contribuir

## 1. Preparar a máquina

- **Java 17 ou superior** (`java -version`)
- **Não precisa instalar o Maven**: use o `mvnw` que já está na pasta `backend/`
- IDE: IntelliJ ou VS Code com o *Extension Pack for Java*
- Python 3.11 (só para a Parte 3 / pasta `ml/`)

## 2. Rodar o backend

```powershell
cd backend
.\mvnw.cmd spring-boot:run        # Windows
./mvnw spring-boot:run            # Linux/Mac/Git Bash
```

| O quê | Endereço |
|-------|----------|
| Swagger (testar a API) | http://localhost:8080/swagger-ui.html |
| Console do banco H2 | http://localhost:8080/h2-console (JDBC URL `jdbc:h2:mem:bancoelas`, usuário `sa`, sem senha) |

Rodar os testes: `.\mvnw.cmd test`

> O banco H2 é **em memória**: zera toda vez que a aplicação reinicia. Os dados de exemplo vêm do `DadosIniciais.java`.

## 3. Variáveis de ambiente (segredos)

Copie `.env.example` para `.env` e preencha. **O `.env` nunca vai para o GitHub** (já está no `.gitignore`).
Para a aplicação enxergar a variável, defina no terminal antes de rodar:

```powershell
$env:GROQ_API_KEY="sua-chave"     # PowerShell
```

ou em *Run → Edit Configurations → Environment variables* no IntelliJ.

## 4. Fluxo do Git

1. Atualize a `main`: `git checkout main` e depois `git pull`
2. Crie sua branch: `git checkout -b feature/parteN-assunto` (ex.: `feature/parte2-transacoes`)
3. Faça **commits pequenos e frequentes**, com mensagem dizendo o que mudou (todas precisam ter commits!)
4. `git push -u origin feature/parteN-assunto` e abra um **Pull Request para a `main`**
5. Outra colega revisa e aprova. **Ninguém faz push direto na `main`**
6. Antes de abrir o PR: `git pull origin main` na sua branch para resolver conflitos na sua máquina

## 5. Onde fica cada coisa (`backend/src/main/java/br/com/bancoelas/`)

| Pacote | O que vai | Molde para copiar |
|--------|-----------|-------------------|
| `model` | Entidades JPA (`@Entity`) e enums | `Conta.java` |
| `dto` | O que a API recebe (`...Request`) e devolve (`...Response`), sempre `record` | `ContaRequest.java`, `ContaResponse.java` |
| `repository` | Interfaces `JpaRepository` | `ContaRepository.java` |
| `service` | **Regras de negócio** | `ContaService.java` |
| `controller` | Endpoints REST, sem regra de negócio | `ContaController.java` |
| `exception` | Tratamento de erros (já pronto) | |
| `config` | Configurações (Swagger, CORS, dados iniciais) | |

## 6. Passo a passo para criar um recurso novo

1. **Entidade** em `model/` (copie `Conta.java`; construtor vazio `protected` é obrigatório)
2. **Repository** em `repository/`
3. **DTOs** em `dto/`, com as validações (`@NotBlank`, `@Positive`...) e mensagens em português
4. **Service** em `service/`: cada regra quebrada vira `throw new RegraNegocioException("mensagem clara")`; coisa não encontrada vira `throw new RecursoNaoEncontradoException("...")`
5. **Controller** em `controller/` com `@Valid` no `@RequestBody` e `@Operation(summary = "...")` para o Swagger
6. **Teste** em `src/test/.../service/` (copie `ContaServiceTest.java`): um teste para o caminho feliz e um para cada regra
7. Conferir no Swagger e rodar `.\mvnw.cmd test`
8. Se mudou algum JSON, atualizar o `docs/CONTRATO-API.md`

## 7. Combinados de código

- Dinheiro é sempre `BigDecimal`, nunca `double`
- Controller **nunca** devolve entidade, só DTO
- Mensagens de erro em português, claras para a usuária final
- Nada de chave, senha ou token escrito no código

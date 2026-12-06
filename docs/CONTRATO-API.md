# 📜 Contrato da API

Este documento é a referência combinada entre o backend e o front: quais endpoints existem e qual JSON cada um recebe e devolve.
O front (Parte 6) pode criar dados falsos (mocks) **exatamente** neste formato e trocar pela API real depois.

- Base local: `http://localhost:8080`
- Swagger (sempre atualizado com o que já existe): `http://localhost:8080/swagger-ui.html`
- Legenda: ✅ já existe · ⬜ a fazer (parte responsável entre parênteses)

---

## ❗ Formato padrão de erro (todas as rotas)

```json
{
  "timestamp": "2026-12-06T15:05:45.12",
  "status": 400,
  "erro": "Bad Request",
  "mensagem": "Dados inválidos. Verifique os campos informados.",
  "caminho": "/api/contas",
  "campos": { "numero": "O número da conta é obrigatório" }
}
```

| Status | Quando |
|:-----:|--------|
| 400 | Dado inválido (validação, JSON malformado, parâmetro errado). `campos` só aparece aqui |
| 401 | Sem token / token inválido (P5) |
| 403 | Perfil sem permissão (P5) |
| 404 | Id/número não existe |
| 409 | Conflito no banco |
| 422 | Regra de negócio quebrada |
| 500 | Erro inesperado (mensagem genérica, detalhes só no log) |

> **Front:** mostre sempre o campo `mensagem` para a usuária e, se houver `campos`, a mensagem embaixo de cada input.

---

## 🏦 Contas ✅ (P1)

| Método | Rota | Descrição |
|-------|------|-----------|
| POST | `/api/contas` | Abrir conta |
| GET | `/api/contas` | Listar contas |
| GET | `/api/contas/{id}` | Buscar por id |
| GET | `/api/contas/numero/{numero}` | Buscar por número |
| PATCH | `/api/contas/{id}/status` | Bloquear/desbloquear: `{ "status": "BLOQUEADA" }` |
| DELETE | `/api/contas/{id}` | Encerrar (só com saldo zerado) |
| PATCH | `/api/contas/{id}/limite-noturno` | 💡 ⬜ (P2) Ajustar o limite do Modo Madrugada Protegida |
| POST | `/api/contas/{id}/emergencia` | 💡 ⬜ (P5) "Estou sofrendo um golpe": bloqueia a conta |

```json
// POST /api/contas
{ "numero": "12345-6", "tipo": "CORRENTE", "saldoInicial": 1500.00 }

// resposta (ContaResponse)
{ "id": 1, "numero": "12345-6", "tipo": "CORRENTE", "saldo": 1500.00,
  "status": "ATIVA", "dataCriacao": "2026-12-06T15:05:43.62" }
```

`tipo`: `CORRENTE` | `POUPANCA` · `status`: `ATIVA` | `BLOQUEADA` | `ENCERRADA`

> ⬜ A P2 vai acrescentar `clienteId` no request, e `cliente: { id, nome }` e `limitePixNoturno` na resposta.

### 💡 Modo Madrugada Protegida ⬜ (P2)

```json
// PATCH /api/contas/{id}/limite-noturno
{ "limitePixNoturno": 500.00 }
// resposta: ContaResponse atualizada
```

Pix entre 0h e 4h acima do limite devolve **422**:
`"Por segurança, Pix de madrugada está limitado a R$ 500,00. Ajuste seu limite ou tente após as 4h."`

### 💡 Estou sofrendo um golpe ⬜ (P5)

```json
// POST /api/contas/{id}/emergencia   (sem corpo)
// resposta
{ "contaId": 1, "status": "BLOQUEADA", "transacoesBloqueadas": 2,
  "proximosPassos": [
    "Registre um boletim de ocorrência.",
    "Peça a devolução pelo MED do Pix em até 80 dias.",
    "Troque suas senhas e não atenda ligações pedindo códigos."
  ] }
```

---

## 👩 Clientes ⬜ (P2)

| Método | Rota | Descrição |
|-------|------|-----------|
| POST | `/api/clientes` | Cadastrar cliente |
| GET | `/api/clientes` | Listar |
| GET | `/api/clientes/{id}` | Buscar |
| GET | `/api/clientes/{id}/contas` | Contas da cliente |

```json
// POST /api/clientes
{ "nome": "Maria Souza", "cpf": "12345678900", "dataNascimento": "1958-03-10", "email": "maria@email.com" }

// resposta
{ "id": 1, "nome": "Maria Souza", "cpf": "123.***.***-00", "idade": 68, "email": "maria@email.com" }
```

---

## 💸 Transações ⬜ (P2 + P3)

| Método | Rota | Descrição |
|-------|------|-----------|
| POST | `/api/transacoes` | Realizar depósito, saque ou transferência |
| GET | `/api/transacoes/{id}` | Detalhe |
| GET | `/api/contas/{id}/transacoes` | Extrato da conta |

```json
// POST /api/transacoes
{ "contaOrigemId": 1, "contaDestinoId": 2, "tipo": "TRANSFERENCIA",
  "modalidade": "PIX", "categoria": "OUTROS", "valor": 4800.00 }

// resposta: 201 se APROVADA, 202 se EM_ANALISE
{ "id": 10, "contaOrigem": "10001-1", "contaDestino": "10002-2", "tipo": "TRANSFERENCIA",
  "modalidade": "PIX", "categoria": "OUTROS", "valor": 4800.00, "dataHora": "2026-12-06T02:15:00",
  "status": "EM_ANALISE", "probabilidadeFraude": 0.87,
  "motivos": [
    "Transação feita de madrugada (entre 0h e 4h)",
    "Conta de destino criada há menos de 30 dias",
    "Primeira transferência para este destino"
  ],
  "mensagem": "Transação retida para análise de segurança." }
```

> 💡 `motivos` (P3) é a resposta para **"Por que fui barrada?"**: o front mostra a lista e a assistente lê a mesma lista. Vem vazia quando a transação é aprovada.

- `tipo`: `DEPOSITO` | `SAQUE` | `TRANSFERENCIA`
- `modalidade`: `PIX` | `TED` | `NAO_SE_APLICA`
- `categoria`: `CONTAS` | `DEPOSITO` | `EDUCACAO` | `FAMILIA` | `LAZER` | `MERCADO` | `OUTROS` | `SALARIO` | `SAUDE` | `TRANSPORTE`
- `status`: `APROVADA` | `EM_ANALISE` | `BLOQUEADA` | `RECUSADA`

---

## 🚨 Alertas de fraude ⬜ (P3)

| Método | Rota | Descrição | Perfil (P5) |
|-------|------|-----------|-------------|
| GET | `/api/alertas?status=PENDENTE` | Listar alertas | ANALISTA |
| GET | `/api/alertas/{id}` | Detalhe | ANALISTA |
| POST | `/api/alertas/{id}/confirmar` | É fraude: transação vira `BLOQUEADA` | ANALISTA |
| POST | `/api/alertas/{id}/liberar` | Não é fraude: transação vira `APROVADA` e movimenta o saldo | ANALISTA |

```json
// GET /api/alertas
[{ "id": 3, "transacaoId": 10, "contaOrigem": "10001-1", "valor": 4800.00,
   "probabilidade": 0.87, "motivos": ["Transação feita de madrugada (entre 0h e 4h)"],
   "dataHora": "2026-12-06T02:15:00", "status": "PENDENTE" }]
```

---

## 💬 Assistente ⬜ (P4)

| Método | Rota | Descrição |
|-------|------|-----------|
| POST | `/api/chat` | Enviar mensagem para a assistente |

```json
// requisição (o front gera o conversaId uma vez e reutiliza)
{ "conversaId": "b7c1e0f2-...", "mensagem": "Por que minha transferência ficou em análise?" }

// resposta
{ "conversaId": "b7c1e0f2-...", "resposta": "Oi! Sou a Elô ..." }
```

> 💡 🕐 "Foi você?": quando a cliente confirma pelo chat, a Elô libera a transação usando uma `@Tool`. Não existe endpoint novo: tudo acontece dentro do `/api/chat`.

---

## 🎬 Demonstração ⬜ (P1) 💡

| Método | Rota | Descrição |
|-------|------|-----------|
| POST | `/api/demo/simular-golpe` | Cria uma transação típica do golpe (Pix de madrugada, destino novo, valor alto) |

```json
// resposta: a TransacaoResponse criada (normalmente EM_ANALISE, com motivos)
```

---

## 🔐 Autenticação ⬜ (P5)

| Método | Rota | Descrição |
|-------|------|-----------|
| POST | `/api/auth/login` | Login |

```json
// requisição
{ "login": "analista", "senha": "123456" }

// resposta
{ "token": "eyJhbGciOi...", "tipo": "Bearer", "perfil": "ANALISTA", "nome": "Ana Analista" }
```

Depois do login, enviar em todas as chamadas: `Authorization: Bearer <token>`.

### Quem pode o quê (aplicar na integração final)

| Rota | CLIENTE | ANALISTA | ADMIN |
|------|:------:|:--------:|:-----:|
| `/api/auth/login`, Swagger | livre | livre | livre |
| `GET` contas/transações | só as suas | todas | todas |
| `POST /api/transacoes` | ✅ | ❌ | ✅ |
| `/api/alertas/**` | ❌ | ✅ | ✅ |
| Criar/bloquear/encerrar conta, cadastrar cliente | ❌ | ❌ | ✅ |
| `/api/chat` | ✅ | ✅ | ✅ |
| `/emergencia` e `/limite-noturno` | só a sua conta | ❌ | ✅ |
| `/api/demo/**` | livre (só para a apresentação) | livre | livre |

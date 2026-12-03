# 🛡️ Detector de Fraudes do Banco Elas

> **Trilha de Dados e IA • ElasTech** — Projeto 3
> **Equipe 3:**  Belinessa, Camila Lopes, Edlaine, Júnia, Vitoria Moraes(Karen) e Taomara

Modelo de Machine Learning em Python que analisa transações bancárias e decide se cada uma é **suspeita de fraude** ou **normal**. Ele será o "cérebro" que, no Projeto Final, vai barrar transações suspeitas antes que o dinheiro saia da conta da cliente.

---

## 📌 Sobre o projeto

- **Base de dados:** `transacoes_equipe_07.csv`: cerca de 1.300 transações simuladas de maio a outubro de 2026.
- **Desafio:** apenas **~4%** das transações são fraudes, e cada equipe tem um tipo de golpe diferente escondido na base.
- **Pista da equipe (Dica de Ouro 2):** criar a coluna **hora do dia**, extraída de `data_hora`.
- **Objetivo:** limpar os dados, descobrir o padrão do golpe, treinar e comparar modelos e salvar o melhor para uso no Projeto Final.

### 🔎 Padrão do golpe encontrado

As fraudes se concentram durante a madrugada, principalmente entre 0h e 4h, com maior ocorrência em transações via Pix.

---

## 📂 Estrutura do repositório

```
.
├── ml/
│   ├── projeto.ipynb              # Notebook com todas as etapas (limpeza → modelo → previsão)
│   ├── transacoes_equipe_07.csv   # Base de dados da equipe
│   ├── modelo_fraude.joblib       # Modelo treinado (gerado na Parte 5)
│   └── colunas.joblib             # Colunas usadas pelo modelo
├── requirements.txt               # Bibliotecas e versões usadas
├── .gitignore
└── README.md
```

---

## ⚙️ Como rodar o projeto

**Pré-requisitos:** Python 3.11 ou superior e VS Code com as extensões *Python* e *Jupyter*. Se preferir, use o Jupyter Lab.

```powershell
# 1. Clonar o repositório
git clone https://github.com/JuniaBS/detector-fraudes-banco-elas.git
cd detector-fraudes-banco-elas

# 2. Criar e ativar o ambiente virtual
py -3.11 -m venv .venv
.venv\Scripts\Activate.ps1

# 3. Instalar as dependências
pip install -r requirements.txt
```

> 💡 Se o `pip` der erro de certificado (`CERTIFICATE_VERIFY_FAILED`), use:
> `pip install --use-feature=truststore -r requirements.txt`

**4.** Abra a pasta raiz do projeto no VS Code, abra `ml/projeto.ipynb`, clique em **Select Kernel** (canto superior direito) e escolha o `.venv`.

**5.** Rode tudo com **Restart → Run All**. O notebook deve rodar do começo ao fim sem erros.

---

## 🧭 Etapas do notebook

| Parte | Etapa | O que é feito |
|:-----:|-------|---------------|
| 1 | **Limpar a casa** | Encontrar e tratar as 5 sujeiras (vazios indevidos, grafia bagunçada, duplicadas e valores impossíveis). Cada decisão é explicada numa célula de texto. Tudo fica reunido na função `limpar(df)`. |
| 2 | **Investigar o golpe** | Taxa geral de fraude, `groupby` em várias colunas e criação da coluna `hora` para revelar o padrão. |
| 3 | **Primeiro modelo** | `DummyClassifier` como base de comparação e `DecisionTreeClassifier(max_depth=4)`, com regras (`export_text`), matriz de confusão e `classification_report`. |
| 4 | **Comparar modelos** | Validação cruzada (5 folds estratificados) entre Árvore e Floresta Aleatória, mais o teste **com e sem** a coluna nova. |
| 5 | **Salvar e prever** | Treino com 100% dos dados, salvamento de `modelo_fraude.joblib` e `colunas.joblib`, e função `prever(transacao)` testada com transações de exemplo. |

---

## 🗂️ Dicionário de dados

| Coluna | Descrição |
|--------|-----------|
| `id_transacao` | Identificador único da operação |
| `data_hora` | Data e horário da transação |
| `conta_origem` | Conta da cliente que fez a operação |
| `idade_cliente` | Idade da titular, em anos |
| `tipo_conta` | `corrente` ou `poupanca` |
| `tipo_transacao` | `deposito`, `saque` ou `transferencia` |
| `modalidade` | `pix`, `ted` ou `nao_se_aplica` |
| `categoria` | Categoria do gasto (ex.: `mercado`, `salario`) |
| `valor` | Valor movimentado (R$) |
| `saldo_antes` | Saldo antes da operação |
| `conta_destino` | Conta que recebeu (vazia se não for transferência) |
| `destino_novo` | `sim` se a cliente nunca transferiu para essa conta |
| `idade_conta_destino_dias` | Idade da conta de destino em dias (vazia ➜ preenchida com `-1`) |
| `transacoes_24h` | Nº de operações da conta nas últimas 24h |
| **`suspeita`** 🎯 | **Alvo:** `1` = fraude, `0` = normal |
| `hora` ✨ | **Coluna criada pela equipe:** hora do dia (0–23) |

---

## 📊 Resultados

| Modelo | F1-Score (CV) |
|--------|:--------------:|
| Árvore de Decisão **com** `hora` | 0,742 |
| Árvore de Decisão **sem** `hora` | 0,797 |
| Floresta Aleatória **com** `hora` | 0,813 |
| Floresta Aleatória **sem** `hora` | 0,813 |

**Modelo escolhido:** Floresta Aleatória.

**Justificativa:** apresentou o melhor F1-Score na validação cruzada e manteve o mesmo desempenho com ou sem a variável `hora`.

Além da validação com o limiar padrão de 0,5, o notebook calcula novamente as métricas da Floresta usando probabilidades out-of-fold e o limiar de 0,3, que é o mesmo adotado no deploy. Essa análise permite comparar o modelo no cenário real de uso e mostra o compromisso entre detectar mais fraudes e gerar mais alertas falsos.

---

## 🔮 Como usar o modelo salvo

Depois de executar o notebook até a Parte 5 a partir da pasta raiz, os artefatos estarão em `ml/modelo_fraude.joblib` e `ml/colunas.joblib`. A função `prever` é criada no próprio notebook e recebe os dados de uma nova transação.

```python
import joblib
import pandas as pd

modelo = joblib.load("ml/modelo_fraude.joblib")
colunas = joblib.load("ml/colunas.joblib")

# No notebook, use a função prever() depois de executar as células da Parte 5:
# resultado = prever(transacao, limiar=0.3)
# print(resultado)
```

---

## 🛠️ Tecnologias

![Python](https://img.shields.io/badge/Python-3776AB?style=for-the-badge&logo=python&logoColor=white)
![pandas](https://img.shields.io/badge/pandas-150458?style=for-the-badge&logo=pandas&logoColor=white)
![scikit-learn](https://img.shields.io/badge/scikit--learn-F7931E?style=for-the-badge&logo=scikitlearn&logoColor=white)
![joblib](https://img.shields.io/badge/joblib-4B8BBE?style=for-the-badge)
![Matplotlib](https://img.shields.io/badge/Matplotlib-11557C?style=for-the-badge)
![seaborn](https://img.shields.io/badge/seaborn-4C72B0?style=for-the-badge)
![Jupyter](https://img.shields.io/badge/Jupyter-F37626?style=for-the-badge&logo=jupyter&logoColor=white)

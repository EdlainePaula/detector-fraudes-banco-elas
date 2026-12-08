from pathlib import Path

import joblib
import pandas as pd
from fastapi import FastAPI, HTTPException
from pydantic import BaseModel

PASTA_ML = Path(__file__).resolve().parent.parent
modelo = joblib.load(PASTA_ML / "modelo_fraude.joblib")
colunas = joblib.load(PASTA_ML / "colunas.joblib")

app = FastAPI(title="API de Fraude - Banco Elas")


class Transacao(BaseModel):
    data_hora: str
    idade_cliente: int
    tipo_conta: str
    tipo_transacao: str
    modalidade: str
    categoria: str
    valor: float
    saldo_antes: float
    destino_novo: str
    idade_conta_destino_dias: float
    transacoes_24h: int
    limiar: float = 0.3


def limpar(df):
    df = df.copy()
    df = df.drop_duplicates()
    df["modalidade"] = df["modalidade"].str.strip().str.lower()
    df = df.dropna(subset=["valor"])
    df["categoria"] = df["categoria"].fillna("nao_informada")
    df = df[df["idade_cliente"].between(18, 100)]
    df = df[df["valor"] > 0]
    df["idade_conta_destino_dias"] = df["idade_conta_destino_dias"].fillna(-1)
    return df


def prever(transacao: dict, limiar: float = 0.3) -> dict:
    df_novo = limpar(pd.DataFrame([transacao]))
    if df_novo.empty:
        raise ValueError("Transacao invalida apos a limpeza dos dados.")
    df_novo["hora"] = pd.to_datetime(df_novo["data_hora"]).dt.hour
    X_novo = df_novo.drop(
        columns=["id_transacao", "conta_origem", "conta_destino", "data_hora", "suspeita"],
        errors="ignore",
    )
    X_novo = pd.get_dummies(X_novo, dtype=int).reindex(columns=colunas, fill_value=0)
    probabilidade = float(modelo.predict_proba(X_novo)[0, 1])
    suspeita = probabilidade >= limiar
    return {
        "suspeita": suspeita,
        "classificacao": "suspeita" if suspeita else "normal",
        "probabilidade": round(probabilidade, 3),
        "limiar": limiar,
    }


@app.get("/saude")
def saude():
    return {"status": "ok"}


@app.post("/prever")
def prever_endpoint(transacao: Transacao):
    dados = transacao.model_dump()
    limiar = dados.pop("limiar")
    try:
        return prever(dados, limiar)
    except ValueError as erro:
        raise HTTPException(status_code=422, detail=str(erro))
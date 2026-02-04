# Loan Approval Insight — Spring Boot API + Machine Learning (FastAPI)

Projeto que demonstra uma **integração completa entre uma API Java (Spring Boot)** e um **serviço de Machine Learning (Python/FastAPI)** para **predição de aprovação de empréstimos**.

✅ API REST funcional
✅ Serviço ML funcional
✅ Predição **unitária**, **batch via JSON** e **batch via CSV**
✅ Contratos claros entre Java (camelCase) e ML (snake_case)
✅ Healthcheck + Actuator
✅ Script de demonstração automatizado (`demo.sh`)

---

## 🧠 Visão Geral

O projeto é composto por **dois serviços independentes**, que se comunicam via HTTP:

### 1️⃣ `loan-prediction-api` — Java / Spring Boot

Responsável por:

* Receber requisições de predição:

  * unitária
  * batch via JSON
  * batch via CSV
* Validar DTOs (Bean Validation)
* Converter contratos **camelCase → snake_case**
* Consumir o serviço de Machine Learning
* Expor healthcheck (Spring Actuator)

---

### 2️⃣ `ml_service` — Python / FastAPI

Responsável por:

* Carregar o modelo treinado (Logistic Regression)
* Executar inferência de aprovação de empréstimo
* Suportar:

  * inferência unitária
  * inferência em lote
  * upload de CSV
* Retornar:

  * probabilidade
  * rótulo (`APPROVED` / `REJECTED`)
  * versão do modelo
  * threshold utilizado

---

## 🧱 Stack Tecnológica

### Backend (API)

* Java 21
* Spring Boot

  * Web
  * Validation
  * WebFlux (WebClient)
  * Actuator
* Swagger / OpenAPI (springdoc)

### Machine Learning

* Python 3.11
* FastAPI
* Pydantic
* Scikit-learn
* Pandas
* Modelo serializado (`joblib`)

---

## 📌 Endpoints Principais

### API Java — `loan-prediction-api` (porta **8083**)

| Método | Endpoint                      | Descrição               |
| ------ | ----------------------------- | ----------------------- |
| POST   | `/api/loan/predict`           | Predição unitária       |
| POST   | `/api/loan/predict/batch`     | Predição batch via JSON |
| POST   | `/api/loan/predict/batch/csv` | Predição batch via CSV  |
| GET    | `/actuator/health`            | Healthcheck             |
| GET    | `/swagger-ui/index.html`      | Documentação interativa |

---

### ML Service — `ml_service` (porta **8000**)

| Método | Endpoint             | Descrição               |
| ------ | -------------------- | ----------------------- |
| GET    | `/health`            | Status do modelo        |
| POST   | `/predict`           | Predição unitária       |
| POST   | `/predict/batch`     | Predição batch via JSON |
| POST   | `/predict/batch/csv` | Predição batch via CSV  |

---

## ▶️ Como Rodar Localmente

### 1️⃣ Rodar o ML Service (Python)

```bash
cd ml_service
python -m venv .venv
source .venv/bin/activate
pip install -r requirements.txt
bash run.sh
```

Serviço disponível em:

```
http://localhost:8000
```

---

### 2️⃣ Rodar a API Java (Spring Boot)

```bash
cd loan-prediction-api
./mvnw spring-boot:run
```

API disponível em:

```
http://localhost:8083
```

Swagger:

```
http://localhost:8083/swagger-ui/index.html
```

---

## 🧪 Testes via Terminal (cURL)

> ⚠️ **Importante**
>
> * **Python ML** usa `snake_case`
> * **API Java** usa `camelCase`

---

### 🔎 Healthchecks

```bash
curl -s http://127.0.0.1:8000/health
curl -s http://127.0.0.1:8083/actuator/health
```

---

## 🐍 Python ML — Predição Unitária (snake_case)

### Exemplo APPROVED

```bash
curl -s -X POST http://127.0.0.1:8000/predict \
  -H "Content-Type: application/json" \
  -d '{
    "features": {
      "gender": "Male",
      "married": "Yes",
      "dependents": "0",
      "education": "Graduate",
      "self_employed": "No",
      "applicant_income": 5849,
      "coapplicant_income": 0,
      "loan_amount": 128,
      "loan_amount_term": 360,
      "credit_history": 1,
      "property_area": "Urban"
    }
  }'
```

---

## 🐍 Python ML — Batch JSON

```bash
curl -s -X POST http://127.0.0.1:8000/predict/batch \
  -H "Content-Type: application/json" \
  -d '{
    "items": [
      {
        "features": {
          "gender": "Male",
          "married": "Yes",
          "dependents": "0",
          "education": "Graduate",
          "self_employed": "No",
          "applicant_income": 5849,
          "coapplicant_income": 0,
          "loan_amount": 128,
          "loan_amount_term": 360,
          "credit_history": 1,
          "property_area": "Urban"
        }
      },
      {
        "features": {
          "gender": "Female",
          "married": "No",
          "dependents": "2",
          "education": "Not Graduate",
          "self_employed": "Yes",
          "applicant_income": 1800,
          "coapplicant_income": 0,
          "loan_amount": 200,
          "loan_amount_term": 240,
          "credit_history": 0,
          "property_area": "Rural"
        }
      }
    ]
  }'
```

---

## 🐍 Python ML — Batch CSV

```bash
curl -s -X POST "http://127.0.0.1:8000/predict/batch/csv" \
  -H "accept: application/json" \
  -F "file=@sample_test.csv;type=text/csv"
```

---

## ☕ Java API — Predição Unitária (camelCase)

```bash
curl -s -X POST http://127.0.0.1:8083/api/loan/predict \
  -H "Content-Type: application/json" \
  -d '{
    "gender": "MALE",
    "married": "YES",
    "dependents": "0",
    "education": "GRADUATE",
    "selfEmployed": "NO",
    "applicantIncome": 5849,
    "coapplicantIncome": 0,
    "loanAmount": 128,
    "loanAmountTerm": 360,
    "creditHistory": 1,
    "propertyArea": "URBAN"
  }'
```

---

## ☕ Java API — Batch JSON

```bash
curl -s -X POST http://127.0.0.1:8083/api/loan/predict/batch \
  -H "Content-Type: application/json" \
  -d '[
    {
      "gender": "MALE",
      "married": "YES",
      "dependents": "0",
      "education": "GRADUATE",
      "selfEmployed": "NO",
      "applicantIncome": 5849,
      "coapplicantIncome": 0,
      "loanAmount": 128,
      "loanAmountTerm": 360,
      "creditHistory": 1,
      "propertyArea": "URBAN"
    },
    {
      "gender": "FEMALE",
      "married": "NO",
      "dependents": "2",
      "education": "NOT_GRADUATE",
      "selfEmployed": "YES",
      "applicantIncome": 1800,
      "coapplicantIncome": 0,
      "loanAmount": 200,
      "loanAmountTerm": 240,
      "creditHistory": 0,
      "propertyArea": "RURAL"
    }
  ]'
```

---

## ☕ Java API — Batch CSV

```bash
curl -s -X POST "http://127.0.0.1:8083/api/loan/predict/batch/csv" \
  -H "accept: application/json" \
  -F "file=@sample_test.csv;type=text/csv"
```

---

## 🤖 Script de Demonstração Automatizado

O projeto inclui um script `demo.sh` na raiz que:

1. Sobe o serviço Python
2. Sobe a API Java
3. Executa healthchecks
4. Executa:

   * predições unitárias
   * batch JSON
   * batch CSV
5. Exibe os resultados no terminal
6. Salva logs
7. Finaliza os serviços

```bash
bash demo.sh
```

---

## 🔐 Observações Técnicas Importantes

* Contratos **explícitos** entre Java e Python
* Conversão automática:

  * Java → camelCase
  * ML → snake_case
* Batch JSON e CSV **não persistem dados**
* CSV exige **ordem exata das colunas**, conforme `feature_names` do modelo

---

## 👤 Autor

**Matheus N. Russo**
Backend Developer | Java | Spring Boot | APIs | Machine Learning Integration



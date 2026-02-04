#!/usr/bin/env bash
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
ML_DIR="${ROOT_DIR}/ml_service"
JAVA_DIR="${ROOT_DIR}/loan-prediction-api"
LOG_DIR="${ROOT_DIR}/logs"

PY_URL="http://127.0.0.1:8000"
JAVA_URL="http://127.0.0.1:8083"

ML_PID=""
JAVA_PID=""

mkdir -p "${LOG_DIR}"

bold() { printf "\033[1m%s\033[0m\n" "$*"; }
ok()   { printf "✅ %s\n" "$*"; }
warn() { printf "⚠️  %s\n" "$*"; }
die()  { printf "❌ %s\n" "$*"; exit 1; }

cleanup() {
  bold "Stopping services..."
  if [[ -n "${JAVA_PID}" ]] && kill -0 "${JAVA_PID}" 2>/dev/null; then
    kill "${JAVA_PID}" || true
  fi
  if [[ -n "${ML_PID}" ]] && kill -0 "${ML_PID}" 2>/dev/null; then
    kill "${ML_PID}" || true
  fi
}
trap cleanup EXIT

wait_http_ok() {
  local url="$1"
  local name="$2"
  local tries=40
  local sleep_s=0.5

  for _ in $(seq 1 "${tries}"); do
    if curl -fsS "${url}" >/dev/null 2>&1; then
      ok "${name} is up: ${url}"
      return 0
    fi
    sleep "${sleep_s}"
  done
  die "${name} did not become ready: ${url}"
}

run_and_log() {
  local title="$1"
  local outfile="$2"
  shift 2
  bold "${title}"
  # shellcheck disable=SC2068
  "$@" | tee "${outfile}"
  echo
}

bold "=== Loan Approval Insight: demo (Python + Java) ==="

# 1) Start Python ML Service
bold "Starting Python ML service..."
pushd "${ML_DIR}" >/dev/null
# usa o run.sh que você já tem
bash run.sh > "${LOG_DIR}/ml_service.log" 2>&1 &
ML_PID=$!
popd >/dev/null

# 2) Start Java API
bold "Starting Java API..."
pushd "${JAVA_DIR}" >/dev/null
# usa Maven Wrapper
./mvnw -q spring-boot:run > "${LOG_DIR}/java_api.log" 2>&1 &
JAVA_PID=$!
popd >/dev/null

# 3) Wait for health endpoints
wait_http_ok "${PY_URL}/health" "Python ML"
wait_http_ok "${JAVA_URL}/actuator/health" "Java API"

# ---------- PYTHON TESTS (snake_case) ----------
bold "=== PYTHON TESTS (snake_case) ==="

run_and_log "PY /predict (APPROVED)" "${LOG_DIR}/py_predict_approved.json" \
  curl -s -X POST "${PY_URL}/predict" -H "Content-Type: application/json" -d '{
    "features": {
      "applicant_income": 5849,
      "coapplicant_income": 0,
      "credit_history": 1,
      "dependents": "0",
      "education": "Graduate",
      "gender": "Male",
      "loan_amount": 128,
      "loan_amount_term": 360,
      "married": "Yes",
      "property_area": "Urban",
      "self_employed": "No"
    }
  }'

run_and_log "PY /predict (REJECTED #1)" "${LOG_DIR}/py_predict_rejected_1.json" \
  curl -s -X POST "${PY_URL}/predict" -H "Content-Type: application/json" -d '{
    "features": {
      "applicant_income": 6000,
      "coapplicant_income": 1500,
      "credit_history": 0,
      "dependents": "1",
      "education": "Graduate",
      "gender": "Male",
      "loan_amount": 180,
      "loan_amount_term": 360,
      "married": "Yes",
      "property_area": "Urban",
      "self_employed": "No"
    }
  }'

run_and_log "PY /predict (REJECTED #2)" "${LOG_DIR}/py_predict_rejected_2.json" \
  curl -s -X POST "${PY_URL}/predict" -H "Content-Type: application/json" -d '{
    "features": {
      "applicant_income": 1800,
      "coapplicant_income": 0,
      "credit_history": 0,
      "dependents": "2",
      "education": "Not Graduate",
      "gender": "Female",
      "loan_amount": 200,
      "loan_amount_term": 240,
      "married": "No",
      "property_area": "Rural",
      "self_employed": "Yes"
    }
  }'

run_and_log "PY /predict/batch (2 items)" "${LOG_DIR}/py_batch.json" \
  curl -s -X POST "${PY_URL}/predict/batch" -H "Content-Type: application/json" -d '{
    "items": [
      { "features": {
        "applicant_income": 5849,
        "coapplicant_income": 0,
        "credit_history": 1,
        "dependents": "0",
        "education": "Graduate",
        "gender": "Male",
        "loan_amount": 128,
        "loan_amount_term": 360,
        "married": "Yes",
        "property_area": "Urban",
        "self_employed": "No"
      }},
      { "features": {
        "applicant_income": 1800,
        "coapplicant_income": 0,
        "credit_history": 0,
        "dependents": "2",
        "education": "Not Graduate",
        "gender": "Female",
        "loan_amount": 200,
        "loan_amount_term": 240,
        "married": "No",
        "property_area": "Rural",
        "self_employed": "Yes"
      }}
    ]
  }'

run_and_log "PY /predict/batch/csv (sample_test.csv)" "${LOG_DIR}/py_csv.json" \
  curl -s -X POST "${PY_URL}/predict/batch/csv" -H "accept: application/json" \
    -F "file=@${ML_DIR}/sample_test.csv;type=text/csv"

# ---------- JAVA TESTS (camelCase) ----------
bold "=== JAVA TESTS (camelCase) ==="

run_and_log "JAVA /api/loan/predict (APPROVED)" "${LOG_DIR}/java_predict_approved.json" \
  curl -s -X POST "${JAVA_URL}/api/loan/predict" -H "Content-Type: application/json" -d '{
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

run_and_log "JAVA /api/loan/predict (REJECTED #1)" "${LOG_DIR}/java_predict_rejected_1.json" \
  curl -s -X POST "${JAVA_URL}/api/loan/predict" -H "Content-Type: application/json" -d '{
    "gender": "MALE",
    "married": "YES",
    "dependents": "1",
    "education": "GRADUATE",
    "selfEmployed": "NO",
    "applicantIncome": 6000,
    "coapplicantIncome": 1500,
    "loanAmount": 180,
    "loanAmountTerm": 360,
    "creditHistory": 0,
    "propertyArea": "URBAN"
  }'

run_and_log "JAVA /api/loan/predict (REJECTED #2)" "${LOG_DIR}/java_predict_rejected_2.json" \
  curl -s -X POST "${JAVA_URL}/api/loan/predict" -H "Content-Type: application/json" -d '{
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
  }'

run_and_log "JAVA /api/loan/predict/batch (2 items)" "${LOG_DIR}/java_batch.json" \
  curl -s -X POST "${JAVA_URL}/api/loan/predict/batch" -H "Content-Type: application/json" -d '[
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

run_and_log "JAVA /api/loan/predict/batch/csv (sample_test.csv)" "${LOG_DIR}/java_csv.json" \
  curl -s -X POST "${JAVA_URL}/api/loan/predict/batch/csv" -H "accept: application/json" \
    -F "file=@${ML_DIR}/sample_test.csv;type=text/csv"

ok "All tests executed. Logs saved in: ${LOG_DIR}"
bold "Tip: open ${LOG_DIR}/ml_service.log and ${LOG_DIR}/java_api.log if you want full service logs."

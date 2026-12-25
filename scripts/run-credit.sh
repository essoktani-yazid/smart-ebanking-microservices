#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "${BASH_SOURCE[0]}")/.."

simulate_telegram=false
start_notifications=true
reuse_infra=false
for option in "$@"; do
  case "$option" in
    --telegram-demo) simulate_telegram=true ;;
    --without-notifications) start_notifications=false ;;
    --reuse-infra) reuse_infra=true ;;
    *) printf 'Option inconnue %s\n' "$option" >&2; exit 2 ;;
  esac
done

log_dir="$PWD/logs/credit"
services=(discovery-service customer-service ebank-service gateway-service credit-service notification-service ebank-bot)
pids=()
mkdir -p "$log_dir"

cleanup() {
  if (( ${#pids[@]} )); then
    kill "${pids[@]}" 2>/dev/null || true
    wait "${pids[@]}" 2>/dev/null || true
  fi
  rm -f "$log_dir/notification-service.pid"
}
trap cleanup EXIT
trap 'exit 130' INT
trap 'exit 143' TERM

wait_http() {
  local name="$1" url="$2" pid="$3"
  for ((attempt=0; attempt<90; attempt++)); do
    if ! kill -0 "$pid" 2>/dev/null; then
      printf '%s s’est arrêté. Consultez %s.\n' "$name" "$log_dir" >&2
      return 1
    fi
    if curl -s --max-time 2 -o /dev/null "$url"; then
      return
    fi
    sleep 1
  done
  printf '%s ne répond pas sur %s.\n' "$name" "$url" >&2
  return 1
}

start_java() {
  local service="$1"
  java -Xmx384m -XX:ActiveProcessorCount=4 -jar "$service/target/$service-0.0.1-SNAPSHOT.jar" --server.address=127.0.0.1 \
    --eureka.instance.ip-address=127.0.0.1 \
    >"$log_dir/$service.log" 2>&1 &
  last_pid=$!
  pids+=("$last_pid")
}

for service in "${services[@]}"; do
  mvn -B -q -f "$service/pom.xml" package -DskipTests
done
(cd angular-front && npm ci --no-audit --no-fund)
if ! "$reuse_infra"; then
  docker compose up -d
fi
issuer="${KEYCLOAK_ISSUER:-http://localhost:8181/realms/ebank}"
keycloak_ready=false
for ((attempt=0; attempt<60; attempt++)); do
  if curl -fsS --max-time 2 -o /dev/null "$issuer/.well-known/openid-configuration"; then
    keycloak_ready=true
    break
  fi
  sleep 1
done
if ! "$keycloak_ready"; then
  printf 'Keycloak ne répond pas sur %s.\n' "$issuer" >&2
  exit 1
fi

if "$simulate_telegram"; then
  export TELEGRAM_TOKEN=100000:local-demo
  export TELEGRAM_USERNAME=EbankCreditDemoBot
  export TELEGRAM_API_BASE_URL=http://127.0.0.1:8078/bot
  python3 scripts/telegram-demo.py >"$log_dir/telegram-demo.log" 2>&1 &
  pids+=("$!")
  wait_http telegram-demo http://localhost:8078 "$!"
fi

start_java discovery-service
wait_http discovery-service http://localhost:8761 "$last_pid"
start_java customer-service
customer_pid=$last_pid
start_java ebank-service
account_pid=$last_pid
start_java credit-service
credit_pid=$last_pid
start_java gateway-service
wait_http gateway-service http://localhost:9999/actuator/health "$last_pid"
wait_http customer-service http://localhost:8056/customers "$customer_pid"
wait_http ebank-service http://localhost:8057/accounts "$account_pid"
wait_http credit-service http://localhost:8059/api/credits "$credit_pid"

if "$start_notifications"; then
  start_java notification-service
  printf '%s\n' "$last_pid" >"$log_dir/notification-service.pid"
  wait_http notification-service http://localhost:8060/api/notifications "$last_pid"
fi

start_java ebank-bot
wait_http ebank-bot http://localhost:8058/actuator/health "$last_pid"

(
  cd angular-front
  exec node node_modules/@angular/cli/bin/ng.js serve --host localhost --proxy-config proxy.conf.json
) >"$log_dir/angular-front.log" 2>&1 &
pids+=("$!")
wait_http angular-front http://localhost:4200/credits "$!"

printf 'Espace crédit disponible sur http://localhost:4200/credits\n'
printf 'Journaux dans %s\n' "$log_dir"
wait

#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "${BASH_SOURCE[0]}")/.."

reference="${1:-}"
if [[ ! "$reference" =~ ^[0-9a-fA-F]{8}(-[0-9a-fA-F]{4}){3}-[0-9a-fA-F]{12}$ ]]; then
  printf 'Usage %s REFERENCE_DEMANDE\n' "$0" >&2
  exit 2
fi

jar=credit-service/target/credit-service-0.0.1-SNAPSHOT.jar
if [[ ! -f "$jar" ]]; then
  mvn -B -q -f credit-service/pom.xml package -DskipTests
fi

exec java -Xmx128m -Dloader.main=net.essoktani.creditservice.CreditEventReplay \
  -cp "$jar" org.springframework.boot.loader.launch.PropertiesLauncher "$reference" \
  "${KAFKA_BOOTSTRAP_SERVERS:-localhost:9092}" "${CREDIT_EVENTS_TOPIC:-ebank.credit.events.v1}"

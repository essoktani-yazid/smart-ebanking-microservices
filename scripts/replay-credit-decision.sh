#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "${BASH_SOURCE[0]}")/.."

reference="${1:-}"
if [[ ! "$reference" =~ ^[0-9a-fA-F-]{36}$ ]]; then
  printf 'Usage %s REFERENCE_DEMANDE\n' "$0" >&2
  exit 2
fi

topic="${CREDIT_EVENTS_TOPIC:-ebank.credit.events.v1}"
kafka_home=/opt/kafka/bin
# Le consommateur console atteint le délai même après avoir lu les événements existants.
event="$(
  {
    docker compose exec -T kafka "$kafka_home/kafka-console-consumer.sh" \
      --bootstrap-server localhost:9092 --topic "$topic" --from-beginning --timeout-ms 4000 || true
  } | jq -c --arg ref "${reference,,}" 'select(.reference == $ref and .type == "DECIDED")' | sed -n '1p'
)"
if [[ -z "$event" ]]; then
  printf 'Aucun événement de décision trouvé pour %s.\n' "$reference" >&2
  exit 1
fi

printf '%s\t%s\n' "${reference,,}" "$event" |
  docker compose exec -T kafka "$kafka_home/kafka-console-producer.sh" \
    --bootstrap-server localhost:9092 --topic "$topic" --property parse.key=true
printf 'Événement %s rejoué pour %s.\n' "$(jq -r .eventId <<<"$event")" "$reference"

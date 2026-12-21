#!/usr/bin/env bash
set -euo pipefail

# Intended for the disposable Linux CI runner, not production.
image="${1:?Usage: test_container_persistence.sh IMAGE}"
: "${DB_URL:?DB_URL is required}"
: "${DB_USER:?DB_USER is required}"
: "${DB_PASSWORD:?DB_PASSWORD is required}"
name=study-task-planner-ci
base=http://127.0.0.1:8080

cleanup() {
  docker logs "$name" || true
  docker rm -f "$name" || true
}
trap cleanup EXIT

start_app() {
  docker run -d --name "$name" --network host \
    -e DB_URL -e DB_USER -e DB_PASSWORD \
    -e SERVER_PORT=8080 -e SERVER_ADDRESS=127.0.0.1 "$image"

  for attempt in {1..30}; do
    if curl -fsS --max-time 3 "$base/api/tasks" >/dev/null 2>&1; then
      curl -fsS --max-time 3 "$base/" >/dev/null
      return 0
    fi
    sleep 2
  done
  echo "Container startup or database connectivity FAILED"
  return 1
}

start_app
echo "Container smoke test PASSED"

created=$(curl -fsS --max-time 10 -X POST "$base/api/tasks" \
  -H 'Content-Type: application/json' \
  -d '{"title":"CI persistence check","dueDate":"2030-01-01","priority":"High"}')
task_id=$(printf '%s' "$created" | python -c \
  'import json,sys; print(json.load(sys.stdin)["id"])')

# Remove the container, not the database. Start a fresh app container.
docker rm -f "$name"
start_app

curl -fsS --max-time 10 "$base/api/tasks" | python -c \
  'import json,sys; tasks=json.load(sys.stdin); task_id=int(sys.argv[1]); assert any(t["id"] == task_id and t["title"] == "CI persistence check" for t in tasks), "Task missing after recreation"' \
  "$task_id"

curl -fsS --max-time 10 -X DELETE "$base/api/tasks/$task_id" >/dev/null
echo "PostgreSQL persistence test PASSED"

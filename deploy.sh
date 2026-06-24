#!/usr/bin/env bash
set -euo pipefail

# ──────────────────────────────────────────────────────────────────────────────
# deploy.sh — one-click prepare and deploy for the ecommerce monorepo
#
# Usage:
#   ./deploy.sh [--clean] [--skip-build] [--skip-monitoring] [--skip-frontend]
#               [--services svc1,svc2,...]
#
# Defaults: build all libs + services, start infra, start all services,
#           start monitoring, start frontend. No clean unless --clean passed.
# ──────────────────────────────────────────────────────────────────────────────

REPO_ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"

# ── colour helpers ─────────────────────────────────────────────────────────────
RED='\033[0;31m'; GREEN='\033[0;32m'; YELLOW='\033[1;33m'
CYAN='\033[0;36m'; BOLD='\033[1m'; RESET='\033[0m'

info()    { echo -e "${CYAN}[deploy]${RESET} $*"; }
success() { echo -e "${GREEN}[✓]${RESET} $*"; }
warn()    { echo -e "${YELLOW}[!]${RESET} $*"; }
error()   { echo -e "${RED}[✗]${RESET} $*" >&2; }
header()  { echo -e "\n${BOLD}━━━ $* ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━${RESET}"; }

# ── defaults ───────────────────────────────────────────────────────────────────
OPT_CLEAN=false
OPT_SKIP_BUILD=false
OPT_SKIP_MONITORING=false
OPT_SKIP_FRONTEND=false
OPT_SERVICES=""   # comma-separated, empty = all

# ── parse args ─────────────────────────────────────────────────────────────────
while [[ $# -gt 0 ]]; do
  case "$1" in
    --clean)            OPT_CLEAN=true ;;
    --skip-build)       OPT_SKIP_BUILD=true ;;
    --skip-monitoring)  OPT_SKIP_MONITORING=true ;;
    --skip-frontend)    OPT_SKIP_FRONTEND=true ;;
    --services)         OPT_SERVICES="${2:-}"; shift ;;
    --services=*)       OPT_SERVICES="${1#--services=}" ;;
    -h|--help)
      sed -n '/^# Usage:/,/^#$/p' "$0" | sed 's/^# \?//'
      exit 0 ;;
    *) error "Unknown option: $1"; exit 1 ;;
  esac
  shift
done

cd "$REPO_ROOT"

# ── known service → build tool mapping ────────────────────────────────────────
declare -A SVC_BUILD=(
  [api-gateway]=gradle
  [product-service]=gradle
  [inventory-service]=gradle
  [order-service]=gradle
  [review-service]=gradle
  [auth-service]=maven
  [cart-service]=maven
  [search-service]=maven
  [payment-service]=maven
  [notification-service]=maven
)
declare -A SVC_PATH=(
  [api-gateway]=services/api-gateway
  [product-service]=services/product-service
  [inventory-service]=services/inventory-service
  [order-service]=services/order-service
  [review-service]=services/review-service
  [auth-service]=services/auth-service
  [cart-service]=services/cart-service
  [search-service]=services/search-service
  [payment-service]=services/payment-service
  [notification-service]=services/notification-service
  # infra services always built
  [discovery-server]=infrastructure/discovery-server
)

# ── resolve target services ────────────────────────────────────────────────────
TARGET_SERVICES=()
if [[ -n "$OPT_SERVICES" ]]; then
  IFS=',' read -ra TARGET_SERVICES <<< "$OPT_SERVICES"
  for svc in "${TARGET_SERVICES[@]}"; do
    if [[ -z "${SVC_PATH[$svc]+set}" ]]; then
      error "Unknown service: $svc. Valid: ${!SVC_PATH[*]}"
      exit 1
    fi
  done
fi

# ── step 1: clean ──────────────────────────────────────────────────────────────
if $OPT_CLEAN; then
  header "Clean — tearing down all stacks"
  docker compose -f docker/docker-compose.monitoring.yml down -v 2>/dev/null || true
  docker compose -f docker/docker-compose.services.yml   down -v 2>/dev/null || true
  docker compose -f docker/docker-compose.infra.yml      down -v 2>/dev/null || true
  success "Stacks torn down"
fi

# ── step 2: build shared libs ──────────────────────────────────────────────────
if ! $OPT_SKIP_BUILD; then
  header "Building shared libraries"
  info "common-events → mavenLocal"
  (cd libs/common-events && ./gradlew publishToMavenLocal -q)
  success "common-events published"

  info "common-proto → mavenLocal"
  (cd libs/common-proto  && ./gradlew publishToMavenLocal -q)
  success "common-proto published"

  info "ecommerce-bom → mavenLocal"
  (cd libs/ecommerce-bom && ./mvnw install -q)
  success "ecommerce-bom installed"
fi

# ── step 3: start infra ────────────────────────────────────────────────────────
header "Starting infrastructure"
docker compose -f docker/docker-compose.infra.yml up -d
success "Infra containers started"

# ── step 4: wait for infra healthy ────────────────────────────────────────────
header "Waiting for infrastructure to be healthy"
INFRA_TIMEOUT=180
INFRA_ELAPSED=0
INFRA_INTERVAL=8

while true; do
  UNHEALTHY=$(docker compose -f docker/docker-compose.infra.yml ps --format json 2>/dev/null \
    | grep -v '^$' \
    | python3 -c "
import sys, json
lines = sys.stdin.read().strip()
# docker compose ps --format json outputs one JSON object per line (not an array)
count = 0
for line in lines.splitlines():
    line = line.strip()
    if not line:
        continue
    try:
        obj = json.loads(line)
    except json.JSONDecodeError:
        continue
    health = obj.get('Health', '')
    state  = obj.get('State', '')
    # containers without health check are fine once running
    if health == 'unhealthy':
        count += 1
    elif health == '' and state != 'running':
        count += 1
print(count)
" 2>/dev/null || echo "error")

  if [[ "$UNHEALTHY" == "error" ]]; then
    # fallback: older docker compose text format
    NOT_HEALTHY=$(docker compose -f docker/docker-compose.infra.yml ps 2>/dev/null \
      | grep -cE '(starting|unhealthy)' || true)
    UNHEALTHY="${NOT_HEALTHY:-1}"
  fi

  if [[ "$UNHEALTHY" == "0" ]]; then
    success "All infra containers healthy (${INFRA_ELAPSED}s)"
    break
  fi

  if [[ "$INFRA_ELAPSED" -ge "$INFRA_TIMEOUT" ]]; then
    error "Infra not healthy after ${INFRA_TIMEOUT}s. Check: docker compose -f docker/docker-compose.infra.yml ps"
    exit 1
  fi

  info "Waiting... ${INFRA_ELAPSED}s elapsed (${UNHEALTHY} not ready)"
  sleep "$INFRA_INTERVAL"
  INFRA_ELAPSED=$(( INFRA_ELAPSED + INFRA_INTERVAL ))
done

# ── step 5: build services ─────────────────────────────────────────────────────
if ! $OPT_SKIP_BUILD; then
  header "Building services"

  declare -a BUILD_PIDS=()
  declare -a BUILD_NAMES=()

  build_service() {
    local name="$1"
    local path="$2"
    local tool="$3"
    if [[ "$tool" == "gradle" ]]; then
      (cd "$path" && ./gradlew build -x test -q 2>&1 | sed "s/^/  [${name}] /") &
    else
      (cd "$path" && ./mvnw package -DskipTests -q 2>&1 | sed "s/^/  [${name}] /") &
    fi
    BUILD_PIDS+=($!)
    BUILD_NAMES+=("$name")
  }

  # infra services always built (services stack depends on them)
  build_service "discovery-server" "infrastructure/discovery-server" "maven"

  if [[ ${#TARGET_SERVICES[@]} -gt 0 ]]; then
    for svc in "${TARGET_SERVICES[@]}"; do
      tool="${SVC_BUILD[$svc]:-maven}"
      build_service "$svc" "${SVC_PATH[$svc]}" "$tool"
    done
  else
    for svc in "${!SVC_BUILD[@]}"; do
      build_service "$svc" "${SVC_PATH[$svc]}" "${SVC_BUILD[$svc]}"
    done
  fi

  info "Building ${#BUILD_PIDS[@]} services in parallel..."

  FAILED=()
  for i in "${!BUILD_PIDS[@]}"; do
    pid="${BUILD_PIDS[$i]}"
    name="${BUILD_NAMES[$i]}"
    if wait "$pid"; then
      success "$name"
    else
      error "$name FAILED"
      FAILED+=("$name")
    fi
  done

  if [[ ${#FAILED[@]} -gt 0 ]]; then
    error "Build failed for: ${FAILED[*]}"
    exit 1
  fi
  success "All builds complete"
fi

# ── step 6: start services ─────────────────────────────────────────────────────
header "Starting services"
if [[ ${#TARGET_SERVICES[@]} -gt 0 ]]; then
  info "Deploying: ${TARGET_SERVICES[*]}"
  docker compose -f docker/docker-compose.services.yml up -d --build --no-deps "${TARGET_SERVICES[@]}"
else
  # exclude frontend — started separately in step 8 to respect --skip-frontend
  docker compose -f docker/docker-compose.services.yml up -d --build --scale frontend=0
fi
success "Services started"

# ── step 7: monitoring ─────────────────────────────────────────────────────────
if ! $OPT_SKIP_MONITORING; then
  header "Starting observability stack"
  docker compose -f docker/docker-compose.monitoring.yml up -d
  success "Monitoring started"
fi

# ── step 8: frontend ───────────────────────────────────────────────────────────
if ! $OPT_SKIP_FRONTEND; then
  if [[ -d frontend ]]; then
    header "Starting frontend"
    docker compose -f docker/docker-compose.services.yml up -d --build frontend
    success "Frontend started → http://localhost:3001"
  else
    warn "frontend/ directory not found — skipping"
  fi
fi

# ── summary ────────────────────────────────────────────────────────────────────
echo ""
echo -e "${BOLD}━━━ Deploy complete ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━${RESET}"
echo -e "  ${GREEN}Eureka${RESET}        http://localhost:8761"
echo -e "  ${GREEN}API Gateway${RESET}   http://localhost:8080"
echo -e "  ${GREEN}Kafka UI${RESET}      http://localhost:8090"
echo -e "  ${GREEN}RabbitMQ UI${RESET}   http://localhost:15672"
if ! $OPT_SKIP_MONITORING; then
  echo -e "  ${GREEN}Grafana${RESET}       http://localhost:3000  (admin / admin_pass)"
  echo -e "  ${GREEN}Zipkin${RESET}        http://localhost:9411"
  echo -e "  ${GREEN}Kibana${RESET}        http://localhost:5601"
fi
if ! $OPT_SKIP_FRONTEND && [[ -d frontend ]]; then
  echo -e "  ${GREEN}Frontend${RESET}      http://localhost:3001"
fi
echo ""
echo -e "  Services register in Eureka within ~60s."
echo -e "  Swagger: ${CYAN}http://localhost:{port}/swagger-ui.html${RESET}"
echo ""

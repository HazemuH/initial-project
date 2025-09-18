.PHONY: help build test bootrun clean docker-build docker-up docker-down docker-logs gateway-shell lint security format \
    build-all docker-build-all docker-up-all docker-logs-all shell-% build-% bootrun-% lint-% security-% \
    docker-force docker-force-all docker-force-% docker-dev-up-all docker-prod-up-all docker-dev-force-all docker-prod-force-all \
    docker-dev-up-% docker-prod-up-% docker-dev-force-% docker-prod-force-% docker-build-dev-all docker-build-prod-all docker-build-dev-% docker-build-prod-%

# Project variables
# Select compose file by environment (dev|prod). Default = dev.
ENV ?= dev
COMPOSE_FILE := docker-compose.$(ENV).yml
COMPOSE := docker compose -f $(COMPOSE_FILE)
SERVICE ?= gateway
MODULES ?= gateway core utility
GRADLEW ?= ./gradlew

help:
	@echo "Available targets:"
	@echo "  build                 Build all modules (Gradle)"
	@echo "  test                  Run tests"
	@echo "  bootrun               Run $(SERVICE) locally via Gradle (SERVICE={gateway|core|utility})"
	@echo "  clean                 Clean build outputs"
	@echo "  docker-build          Build $(SERVICE) image with compose (ENV={dev|prod}, default dev)"
	@echo "  docker-up             Start $(SERVICE) (and deps) with compose (ENV={dev|prod})"
	@echo "  docker-down           Stop all compose services"
	@echo "  docker-logs           Tail logs for $(SERVICE)"
	@echo "  gateway-shell         Exec into running gateway container"
	@echo "  lint                  Run Checkstyle and PMD for $(SERVICE)"
	@echo "  security              Run OWASP Dependency Check for $(SERVICE)"
	@echo "  format                Apply code formatting if configured"
	@echo "  docker-force          Force rebuild (no cache, pull) and force-recreate $(SERVICE) (ENV={dev|prod})"
	@echo "  docker-dev-up-all     Start all services with docker-compose.dev.yml"
	@echo "  docker-prod-up-all    Start all services with docker-compose.prod.yml"
	@echo "  docker-dev-force-all  Force rebuild & recreate all (dev compose)"
	@echo "  docker-prod-force-all Force rebuild & recreate all (prod compose)"
	@echo ""
	@echo "Pattern targets (replace <mod> with gateway|core|utility):"
	@echo "  build-<mod>           Build a single module"
	@echo "  bootrun-<mod>         Run a single module via Gradle"
	@echo "  docker-build-<mod>    Build one service image (ENV={dev|prod})"
	@echo "  docker-up-<mod>       Start one service (ENV={dev|prod})"
	@echo "  docker-logs-<mod>     Tail logs for one service"
	@echo "  shell-<mod>           Exec into a running service"
	@echo "  lint-<mod>            Run Checkstyle and PMD for one module"
	@echo "  security-<mod>        Run Dependency Check for one module"
	@echo "  docker-force-<mod>    Force rebuild (no cache, pull) and force-recreate one service (ENV={dev|prod})"
	@echo ""
	@echo "All services shortcuts:"
	@echo "  build-all             Build all modules"
	@echo "  docker-build-all      Build images for: $(MODULES) (ENV={dev|prod})"
	@echo "  docker-up-all         Start: $(MODULES) (ENV={dev|prod})"
	@echo "  docker-logs-all       Tail logs for: $(MODULES)"
	@echo "  docker-force-all      Force rebuild (no cache, pull) and force-recreate all services (ENV={dev|prod})"

build:
	$(GRADLEW) clean build --no-daemon

test:
	$(GRADLEW) test --no-daemon

bootrun:
	$(GRADLEW) :$(SERVICE):bootRun --no-daemon

clean:
	$(GRADLEW) clean --no-daemon

# Per-module Gradle helpers
build-%:
	$(GRADLEW) :$*:build --no-daemon

bootrun-%:
	$(GRADLEW) :$*:bootRun --no-daemon

# Docker Compose lifecycle (single service)

docker-build:
	$(COMPOSE) build --no-cache $(SERVICE)

# Force rebuild (no cache, pull) and force recreate container(s)
docker-force:
	$(COMPOSE) build --no-cache --pull $(SERVICE)
	$(COMPOSE) up -d --force-recreate --remove-orphans $(SERVICE)

docker-up:
	$(COMPOSE) up -d $(SERVICE)

# ENV-aware helpers
docker-up-dev:
	$(MAKE) docker-up ENV=dev SERVICE=$(SERVICE)

docker-up-prod:
	$(MAKE) docker-up ENV=prod SERVICE=$(SERVICE)

docker-down:
	$(COMPOSE) down

docker-logs:
	$(COMPOSE) logs -f $(SERVICE)

# Docker Compose lifecycle (per-service pattern)

docker-build-%:
	$(COMPOSE) build --no-cache $*

# ENV-aware per-service helpers (must be before generic docker-up-% for pattern matching)
docker-up-dev-%:
	$(MAKE) docker-up-$* ENV=dev

docker-up-prod-%:
	$(MAKE) docker-up-$* ENV=prod

# Generic per-service up (kept after profile-specific rules)
docker-up-%:
	$(COMPOSE) up -d $*

# Force rebuild and recreate for a single service
docker-force-%:
	$(COMPOSE) build --no-cache --pull $*
	$(COMPOSE) up -d --force-recreate --remove-orphans $*

# All services shortcuts

build-all:
	$(GRADLEW) clean build --no-daemon

docker-build-all:
	$(COMPOSE) build $(MODULES)

docker-build-dev-all:
	$(MAKE) docker-build-all ENV=dev

docker-build-prod-all:
	$(MAKE) docker-build-all ENV=prod

# Force rebuild and recreate for all services
docker-force-all:
	$(COMPOSE) build --no-cache --pull $(MODULES)
	$(COMPOSE) up -d --force-recreate --remove-orphans $(MODULES)

docker-dev-force-all:
	$(MAKE) docker-force-all ENV=dev

docker-prod-force-all:
	$(MAKE) docker-force-all ENV=prod

docker-force-all:
	$(COMPOSE) build --no-cache --pull $(MODULES)
	$(COMPOSE) up -d --force-recreate --remove-orphans $(MODULES)

docker-up-all:
	$(COMPOSE) up -d $(MODULES)

# ENV-aware all-services helpers
docker-dev-up-all:
	$(MAKE) docker-up-all ENV=dev

docker-prod-up-all:
	$(MAKE) docker-up-all ENV=prod

docker-logs-all:
	$(COMPOSE) logs -f $(MODULES)

# Shell helpers

gateway-shell:
	@cid=$$($(COMPOSE) ps -q gateway); \
	if [ -z "$$cid" ]; then echo "gateway is not running"; exit 1; fi; \
	docker exec -it $$cid sh

shell-%:
	@cid=$$($(COMPOSE) ps -q $*); \
	if [ -z "$$cid" ]; then echo "$* is not running"; exit 1; fi; \
	docker exec -it $$cid sh

# Quality and security

lint:
	$(GRADLEW) :$(SERVICE):checkstyleMain :$(SERVICE):pmdMain --no-daemon

security:
	$(GRADLEW) :$(SERVICE):dependencyCheckAnalyze --no-daemon

lint-%:
	$(GRADLEW) :$*:checkstyleMain :$*:pmdMain --no-daemon

security-%:
	$(GRADLEW) :$*:dependencyCheckAnalyze --no-daemon

format:
	@echo "Configure your formatter task or IDE settings; no-op here" 
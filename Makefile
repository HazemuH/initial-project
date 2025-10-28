.PHONY: help build test bootrun clean docker-build docker-up docker-down docker-logs gateway-shell lint security format \
	build-all docker-build-all docker-up-all docker-logs-all shell-% build-% bootrun-% lint-% security-% \
	docker-force docker-force-all docker-force-% docker-force-dev-all docker-force-prod-all docker-force-dev-% docker-force-prod-%

# Project variables
COMPOSE ?= docker compose
SERVICE ?= gateway
MODULES ?= gateway core utility adminer
GRADLEW ?= ./gradlew

help:
	@echo "Available targets:"
	@echo "  build                 Build all modules (Gradle)"
	@echo "  test                  Run tests"
	@echo "  bootrun               Run $(SERVICE) locally via Gradle (SERVICE={gateway|core|utility})"
	@echo "  clean                 Clean build outputs"
	@echo "  docker-build          Build $(SERVICE) image with compose"
	@echo "  docker-up             Start $(SERVICE) (and deps) with compose"
	@echo "  docker-down           Stop all compose services"
	@echo "  docker-logs           Tail logs for $(SERVICE)"
	@echo "  gateway-shell         Exec into running gateway container"
	@echo "  lint                  Run Checkstyle and PMD for $(SERVICE)"
	@echo "  security              Run OWASP Dependency Check for $(SERVICE)"
	@echo "  format                Apply code formatting if configured"
	@echo "  docker-force          Force rebuild (no cache, pull) and force-recreate $(SERVICE)"
	@echo "  docker-up-dev         Start $(SERVICE) with SPRING_PROFILES_ACTIVE=dev"
	@echo "  docker-up-prod        Start $(SERVICE) with SPRING_PROFILES_ACTIVE=prod"
	@echo ""
	@echo "Pattern targets (replace <mod> with gateway|core|utility):"
	@echo "  build-<mod>           Build a single module"
	@echo "  bootrun-<mod>         Run a single module via Gradle"
	@echo "  docker-build-<mod>    Build one service image"
	@echo "  docker-up-<mod>       Start one service"
	@echo "  docker-logs-<mod>     Tail logs for one service"
	@echo "  shell-<mod>           Exec into a running service"
	@echo "  lint-<mod>            Run Checkstyle and PMD for one module"
	@echo "  security-<mod>        Run Dependency Check for one module"
	@echo "  docker-force-<mod>    Force rebuild (no cache, pull) and force-recreate one service"
	@echo "  docker-force-dev-<mod> Force rebuild + recreate one service with dev profile"
	@echo "  docker-force-prod-<mod> Force rebuild + recreate one service with prod profile"
	@echo ""
	@echo "All services shortcuts:"
	@echo "  build-all             Build all modules"
	@echo "  docker-build-all      Build images for: $(MODULES)"
	@echo "  docker-up-all         Start: $(MODULES)"
	@echo "  docker-logs-all       Tail logs for: $(MODULES)"
	@echo "  docker-force-all      Force rebuild (no cache, pull) and force-recreate all services"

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

# Profile-aware helpers
docker-up-dev:
	SPRING_PROFILES_ACTIVE=dev $(COMPOSE) up -d $(SERVICE)

docker-up-prod:
	SPRING_PROFILES_ACTIVE=prod $(COMPOSE) up -d $(SERVICE)

docker-down:
	$(COMPOSE) down

docker-logs:
	$(COMPOSE) logs -f $(SERVICE)

# Docker Compose lifecycle (per-service pattern)

docker-build-%:
	$(COMPOSE) build --no-cache $*

# Profile-aware per-service helpers (must be before generic docker-up-% for pattern matching)
docker-up-dev-%:
	SPRING_PROFILES_ACTIVE=dev $(COMPOSE) up -d $*

docker-up-prod-%:
	SPRING_PROFILES_ACTIVE=prod $(COMPOSE) up -d $*

# Generic per-service up (kept after profile-specific rules)
docker-up-%:
	$(COMPOSE) up -d $*

# Force rebuild and recreate for a single service with dev profile (put specific rules before generic)
docker-force-dev-%:
	SPRING_PROFILES_ACTIVE=dev $(COMPOSE) build --no-cache --pull $*
	SPRING_PROFILES_ACTIVE=dev $(COMPOSE) up -d --force-recreate --remove-orphans $*

# Force rebuild and recreate for a single service with prod profile
docker-force-prod-%:
	SPRING_PROFILES_ACTIVE=prod $(COMPOSE) build --no-cache --pull $*
	SPRING_PROFILES_ACTIVE=prod $(COMPOSE) up -d --force-recreate --remove-orphans $*

# Generic fallback (must come AFTER the profile-specific rules)
docker-force-%:
	$(COMPOSE) build --no-cache --pull $*
	$(COMPOSE) up -d --force-recreate --remove-orphans $*

# All services shortcuts

build-all:
	$(GRADLEW) clean build --no-daemon

docker-build-all:
	$(COMPOSE) build --no-cache $(MODULES)

# Force rebuild and recreate for all services
docker-force-dev-all:
	SPRING_PROFILES_ACTIVE=dev $(COMPOSE) build --no-cache --pull $(MODULES)
	SPRING_PROFILES_ACTIVE=dev $(COMPOSE) up -d --force-recreate --remove-orphans $(MODULES)

docker-force-prod-all:
	SPRING_PROFILES_ACTIVE=prod $(COMPOSE) build --no-cache --pull $(MODULES)
	SPRING_PROFILES_ACTIVE=prod $(COMPOSE) up -d --force-recreate --remove-orphans $(MODULES)

docker-force-all:
	$(COMPOSE) build --no-cache --pull $(MODULES)
	$(COMPOSE) up -d --force-recreate --remove-orphans $(MODULES)

docker-up-all:
	$(COMPOSE) up -d $(MODULES)

# Profile-aware all-services helpers
docker-up-dev-all:
	SPRING_PROFILES_ACTIVE=dev $(COMPOSE) up -d $(MODULES)

docker-up-prod-all:
	SPRING_PROFILES_ACTIVE=prod $(COMPOSE) up -d $(MODULES)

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
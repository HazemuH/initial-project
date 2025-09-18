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
DOCKER ?= docker
NETWORK_NAME ?= shared-network
SHARE_DIR ?= ./sharing

# Image tags and names (defaults). Compose file expects these env vars.
ifeq ($(ENV),prod)
IMAGE_TAG ?= prod
else
IMAGE_TAG ?= dev
endif
GATEWAY_IMAGE ?= gateway:$(IMAGE_TAG)
CORE_IMAGE ?= core:$(IMAGE_TAG)
UTILITY_IMAGE ?= utility:$(IMAGE_TAG)
COMPOSE_ENV := GATEWAY_IMAGE=$(GATEWAY_IMAGE) CORE_IMAGE=$(CORE_IMAGE) UTILITY_IMAGE=$(UTILITY_IMAGE)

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
	@echo "  docker-network        Ensure external compose network ($(NETWORK_NAME)) exists"
	@echo "  docker-share          Ensure host shared dir exists ($(SHARE_DIR))"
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

# Docker image build helpers

images-build-gateway:
	$(DOCKER) build -f gateway/Dockerfile -t $(GATEWAY_IMAGE) .

images-build-core:
	$(DOCKER) build -f core/Dockerfile -t $(CORE_IMAGE) .

images-build-utility:
	$(DOCKER) build -f utility/Dockerfile -t $(UTILITY_IMAGE) .

images-build-all: images-build-gateway images-build-core images-build-utility

# Docker network ensure
docker-network docker-network-ensure:
	@$(DOCKER) network inspect $(NETWORK_NAME) >/dev/null 2>&1 || { \
		echo "Creating network $(NETWORK_NAME)..."; \
		$(DOCKER) network create $(NETWORK_NAME); \
	}

docker-share docker-share-ensure:
	@mkdir -p $(SHARE_DIR)

# Docker Compose lifecycle (single service)

docker-build:
	@case "$(SERVICE)" in \
		gateway) $(MAKE) images-build-gateway ENV=$(ENV) ;; \
		core) $(MAKE) images-build-core ENV=$(ENV) ;; \
		utility) $(MAKE) images-build-utility ENV=$(ENV) ;; \
		*) echo "Unknown SERVICE=$(SERVICE). Use gateway|core|utility"; exit 1 ;; \
	esac

# Force rebuild (no cache, pull) and force recreate container(s)
docker-force:
	$(MAKE) docker-network-ensure docker-share-ensure
	$(MAKE) docker-build ENV=$(ENV) SERVICE=$(SERVICE)
	SHARE_DIR=$(SHARE_DIR) $(COMPOSE_ENV) $(COMPOSE) up -d --force-recreate --remove-orphans $(SERVICE)

docker-up:
	$(MAKE) docker-network-ensure docker-share-ensure
	SHARE_DIR=$(SHARE_DIR) $(COMPOSE_ENV) $(COMPOSE) up -d $(SERVICE)

# ENV-aware helpers
docker-up-dev:
	$(MAKE) docker-up ENV=dev SERVICE=$(SERVICE)

docker-up-prod:
	$(MAKE) docker-up ENV=prod SERVICE=$(SERVICE)

docker-down:
	$(COMPOSE_ENV) $(COMPOSE) down

docker-logs:
	$(COMPOSE_ENV) $(COMPOSE) logs -f $(SERVICE)

# Docker Compose lifecycle (per-service pattern)

docker-build-%:
	$(MAKE) docker-build ENV=$(ENV) SERVICE=$*

# ENV-aware per-service helpers (must be before generic docker-up-% for pattern matching)
docker-up-dev-%:
	$(MAKE) docker-up-$* ENV=dev

docker-up-prod-%:
	$(MAKE) docker-up-$* ENV=prod

# Generic per-service up (kept after profile-specific rules)
docker-up-%:
	$(MAKE) docker-network-ensure docker-share-ensure
	SHARE_DIR=$(SHARE_DIR) $(COMPOSE_ENV) $(COMPOSE) up -d $*

# Force rebuild and recreate for a single service
docker-force-%:
	$(MAKE) docker-network-ensure docker-share-ensure
	$(MAKE) docker-build ENV=$(ENV) SERVICE=$*
	SHARE_DIR=$(SHARE_DIR) $(COMPOSE_ENV) $(COMPOSE) up -d --force-recreate --remove-orphans $*

# All services shortcuts

build-all:
	$(GRADLEW) clean build --no-daemon

docker-build-all:
	$(MAKE) images-build-all ENV=$(ENV)

docker-build-dev-all:
	$(MAKE) docker-build-all ENV=dev

docker-build-prod-all:
	$(MAKE) docker-build-all ENV=prod

# Force rebuild and recreate for all services
docker-force-all:
	$(MAKE) docker-network-ensure docker-share-ensure
	$(MAKE) images-build-all ENV=$(ENV)
	SHARE_DIR=$(SHARE_DIR) $(COMPOSE_ENV) $(COMPOSE) up -d --force-recreate --remove-orphans $(MODULES)

docker-dev-force-all:
	$(MAKE) docker-force-all ENV=dev

docker-prod-force-all:
	$(MAKE) docker-force-all ENV=prod

# (removed duplicate docker-force-all definition)

docker-up-all:
	$(MAKE) docker-network-ensure docker-share-ensure
	SHARE_DIR=$(SHARE_DIR) $(COMPOSE_ENV) $(COMPOSE) up -d $(MODULES)

# ENV-aware all-services helpers
docker-dev-up-all:
	$(MAKE) docker-up-all ENV=dev

docker-prod-up-all:
	$(MAKE) docker-up-all ENV=prod

docker-logs-all:
	$(COMPOSE_ENV) $(COMPOSE) logs -f $(MODULES)

# Shell helpers

gateway-shell:
	@cid=$$($(COMPOSE_ENV) $(COMPOSE) ps -q gateway); \
	if [ -z "$$cid" ]; then echo "gateway is not running"; exit 1; fi; \
	docker exec -it $$cid sh

shell-%:
	@cid=$$($(COMPOSE_ENV) $(COMPOSE) ps -q $*); \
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
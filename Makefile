SBT ?= sbt

SBT_JAVA_OPTS := -Dsbt.boot.directory=$(CURDIR)/.sbt-boot \
	-Dsbt.global.base=$(CURDIR)/.sbt-global \
	-Dsbt.ivy.home=$(CURDIR)/.ivy2 \
	-Dsbt.coursier.home=$(CURDIR)/.coursier

ifeq ($(OS),Windows_NT)
JAVA_HOME ?= $(USERPROFILE)/.jdks/ms-21.0.10
COURSIER_BIN ?= $(LOCALAPPDATA)/Coursier/data/bin

define run_sbt
	@powershell.exe -NoProfile -ExecutionPolicy Bypass -Command "$$env:JAVA_HOME='$(JAVA_HOME)'; $$env:PATH='$(JAVA_HOME)/bin;$(COURSIER_BIN);' + $$env:PATH; $$env:JAVA_OPTS='$(SBT_JAVA_OPTS)'; $(SBT) $(1)"
endef
else
define run_sbt
	@JAVA_OPTS='$(SBT_JAVA_OPTS)' $(SBT) $(1)
endef
endif

.DEFAULT_GOAL := help

.PHONY: help compile test fmt format fmt-check lint lint-check check bloop clean run module

help:
	@echo "superposition dev commands"
	@echo ""
	@echo "  make compile              Compile all modules"
	@echo "  make test                 Run all tests"
	@echo "  make fmt                  Format Scala and sbt files"
	@echo "  make fmt-check            Check formatting"
	@echo "  make lint                 Run Scalafix"
	@echo "  make lint-check           Check Scalafix rules"
	@echo "  make check                Run compile, tests, format check, and lint check"
	@echo "  make bloop                Generate Metals/Bloop build files"
	@echo "  make clean                Run sbt clean"
	@echo "  make run                  Run the local app placeholder"
	@echo "  make module MODULE=coreDomain TASK=test"

compile:
	$(call run_sbt,compile)

test:
	$(call run_sbt,test)

fmt format:
	$(call run_sbt,fmt)

fmt-check:
	$(call run_sbt,fmtCheck)

lint:
	$(call run_sbt,lint)

lint-check:
	$(call run_sbt,"scalafixAll --check")

check:
	$(call run_sbt,check)

bloop:
	$(call run_sbt,bloopInstall)

clean:
	$(call run_sbt,clean)

run:
	@echo "Local runtime is not wired yet."
	@echo "Use infra/docker/docker-compose.yml as the starting point for future Neo4j and Kafka wiring."

module:
ifndef MODULE
	$(error MODULE is required, for example: make module MODULE=coreDomain TASK=test)
endif
	$(call run_sbt,$(MODULE)/$(or $(TASK),compile))

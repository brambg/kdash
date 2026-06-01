all: help
TAG = kdash
SHELL=/bin/bash
SHADOW_JAR=kdash/build/libs/kdash-all.jar
NEWER_SOURCE_FILES=$(shell find */src/main -newer $(SHADOW_JAR) -type f)
RED=\033[1;31m
GREEN=\033[1;32m
YELLOW=\033[1;33m
BLUE=\033[1;34m
RESET=\033[0m

~/bin/kdash: kdash/src/main/bash/kdash.sh
	cp -a $< $@

~/.libs/kdash.jar: $(SHADOW_JAR)
	cp -a $< $@

$(SHADOW_JAR): $(NEWER_SOURCE_FILES)
	./gradlew shadowJar

.PHONY: test
test:
	./gradlew test

.PHONY: clean
clean:
	./gradlew clean
	rm -rf build

.PHONY: run
run:
	./gradlew run

.PHONY: install
install: ~/bin/kdash ~/.libs/kdash.jar

.PHONY: help
help:
	@echo -e "make-tools for $(GREEN)$(TAG)$(RESET)"
	@echo
	@echo -e "Please use \`$(YELLOW)make <target>$(RESET)', where $(YELLOW)<target>$(RESET) is one of:"
	@echo -e "  $(BLUE)test$(RESET)          - to test the project"
	@echo -e "  $(BLUE)clean$(RESET)         - to remove generated work files"
	@echo -e "  $(BLUE)run$(RESET)           - to run the $(TAG) app"
	@echo -e "  $(BLUE)install$(RESET)       - to install $(TAG) in ~/bin/"

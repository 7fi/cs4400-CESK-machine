JAVAC = javac
JAVA = java
SRC_DIR = Other
BUILD_DIR = build
MAIN = xparse

SOURCES = $(shell find $(SRC_DIR) -name "*.java")

all: xparse

$(BUILD_DIR):
	mkdir -p $(BUILD_DIR)

classes: $(SOURCES) | $(BUILD_DIR)
	$(JAVAC) -d $(BUILD_DIR) $(SOURCES)

xparse: classes
	@echo '#!/usr/bin/env bash' > xparse
	@echo 'exec $(JAVA) -cp $(BUILD_DIR) $(MAIN) "$$@"' >> xparse
	chmod +x xparse

clean:
	rm -rf $(BUILD_DIR) xparse

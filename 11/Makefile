JAVAC = javac
JAVA = java
SRC_DIR = Other
BUILD_DIR = build
MAIN = Main

SOURCES = $(shell find $(SRC_DIR) -name "*.java")

all: xlink

$(BUILD_DIR):
	mkdir -p $(BUILD_DIR)

classes: $(SOURCES) | $(BUILD_DIR)
	$(JAVAC) -d $(BUILD_DIR) $(SOURCES)

xlink: classes
	@echo '#!/usr/bin/env bash' > xlink
	@echo 'exec $(JAVA) -cp $(BUILD_DIR) $(MAIN) "$$@"' >> xlink
	chmod +x xlink

clean:
	rm -rf $(BUILD_DIR) xlink

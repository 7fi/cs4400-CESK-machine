JAVAC = javac
JAVA = java
SRC_DIR = Other
BUILD_DIR = build
MAIN = Main

SOURCES = $(shell find $(SRC_DIR) -name "*.java")

all: xrun

$(BUILD_DIR):
	mkdir -p $(BUILD_DIR)

classes: $(SOURCES) | $(BUILD_DIR)
	$(JAVAC) -d $(BUILD_DIR) $(SOURCES)

xrun: classes
	@echo '#!/usr/bin/env bash' > xrun
	@echo 'exec $(JAVA) -cp $(BUILD_DIR) $(MAIN) "$$@"' >> xrun
	chmod +x xrun

clean:
	rm -rf $(BUILD_DIR) xrun

JAVAC = javac
JAVA = java
SRC_DIR = Other
BUILD_DIR = build
MAIN = Main

SOURCES = $(shell find $(SRC_DIR) -name "*.java")

all: xclass

$(BUILD_DIR):
	mkdir -p $(BUILD_DIR)

classes: $(SOURCES) | $(BUILD_DIR)
	$(JAVAC) -d $(BUILD_DIR) $(SOURCES)

xclass: classes
	@echo '#!/usr/bin/env bash' > xclass
	@echo 'exec $(JAVA) -cp $(BUILD_DIR) $(MAIN) "$$@"' >> xclass
	chmod +x xclass

clean:
	rm -rf $(BUILD_DIR) xclass

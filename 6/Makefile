JAVAC = javac
JAVA = java
SRC_DIR = Other
BUILD_DIR = build
MAIN = Main

SOURCES = $(shell find $(SRC_DIR) -name "*.java")

all: xcesk

$(BUILD_DIR):
	mkdir -p $(BUILD_DIR)

classes: $(SOURCES) | $(BUILD_DIR)
	$(JAVAC) -d $(BUILD_DIR) $(SOURCES)

xcesk: classes
	@echo '#!/usr/bin/env bash' > xcesk
	@echo 'exec $(JAVA) -cp $(BUILD_DIR) $(MAIN) "$$@"' >> xcesk
	chmod +x xcesk

clean:
	rm -rf $(BUILD_DIR) xcesk

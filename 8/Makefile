JAVAC = javac
JAVA = java
SRC_DIR = Other
BUILD_DIR = build
MAIN = Main

SOURCES = $(shell find $(SRC_DIR) -name "*.java")

all: xmodule

$(BUILD_DIR):
	mkdir -p $(BUILD_DIR)

classes: $(SOURCES) | $(BUILD_DIR)
	$(JAVAC) -d $(BUILD_DIR) $(SOURCES)

xmodule: classes
	@echo '#!/usr/bin/env bash' > xmodule
	@echo 'exec $(JAVA) -cp $(BUILD_DIR) $(MAIN) "$$@"' >> xmodule
	chmod +x xmodule

clean:
	rm -rf $(BUILD_DIR) xmodule

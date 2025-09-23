JAVAC = javac
JAVA = java
SRC_DIR = Other
BUILD_DIR = build
MAIN = xcsk

SOURCES = $(shell find $(SRC_DIR) -name "*.java")

all: xcsk

$(BUILD_DIR):
	mkdir -p $(BUILD_DIR)

classes: $(SOURCES) | $(BUILD_DIR)
	$(JAVAC) -d $(BUILD_DIR) $(SOURCES)

xcsk: classes
	@echo '#!/usr/bin/env bash' > xcsk
	@echo 'exec $(JAVA) -cp $(BUILD_DIR) $(MAIN) "$$@"' >> xcsk
	chmod +x xcsk

clean:
	rm -rf $(BUILD_DIR) xcsk

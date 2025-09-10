JAVAC=javac
JAVA=java
SRC_DIR=Other
BUILD_DIR=build
PKG_DIR=$(SRC_DIR)/jfkbits

SOURCES=$(PKG_DIR)/Atom.java \
        $(PKG_DIR)/StringAtom.java \
        $(PKG_DIR)/ExprList.java \
        $(PKG_DIR)/Token.java \
        $(PKG_DIR)/LispTokenizer.java \
        $(PKG_DIR)/LispParser.java \
        $(PKG_DIR)/xcount.java

all: xcount

$(BUILD_DIR)/%.class: $(SRC_DIR)/%.java
	mkdir -p $(BUILD_DIR)
	$(JAVAC) -d $(BUILD_DIR) $<

classes: $(SOURCES)
	mkdir -p $(BUILD_DIR)
	$(JAVAC) -d $(BUILD_DIR) $(SOURCES)

xcount: classes
	@echo '#!/usr/bin/env bash' > xcount
	@echo 'exec java -cp build jfkbits.xcount' >> xcount
	chmod +x xcount

clean:
	rm -rf $(BUILD_DIR) xcount
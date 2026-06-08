#!/bin/bash
JAVAFX_PATH="/usr/share/java/java-openjfx"
LIB_PATH="/usr/lib/java-openjfx"

echo "Compiling..."
javac --module-path "$JAVAFX_PATH" \
      --add-modules javafx.controls \
      RainbowCounter.java

if [ $? -eq 0 ]; then
    echo "Running with graphics fixes..."
    
    export GDK_BACKEND=x11
    
    java --module-path "$JAVAFX_PATH" \
         --add-modules javafx.controls \
         -Djava.library.path="$LIB_PATH" \
         -Dprism.order=sw \
         -Dprism.verbose=true \
         RainbowCounter
else
    echo "Compilation failed!"
fi

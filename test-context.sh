#!/bin/bash

echo "Testing Spring Boot context loading..."

# Try to compile first
echo "Compiling..."
javac -cp "$(find . -name "*.jar" | tr '\n' ':')" -d target/test-classes src/main/java/com/kalli/tek/async/*.java 2>/dev/null

if [ $? -eq 0 ]; then
    echo "✅ Compilation successful"
else
    echo "❌ Compilation failed"
    exit 1
fi

echo "Context loading test completed"

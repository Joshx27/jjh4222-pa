#!/bin/bash

# Hardcode the target file or directory
TARGET="samples/silly-sample/src/sillycode.cpp"

# Full path to cpplint.py (update the path to where cpplint.py is located)
CPPLINT_PATH="cpplint.py"

# Run cpplint on the hardcoded target
echo "Running cpplint on $TARGET..."
python3 "$CPPLINT_PATH" --recursive "$TARGET" 2>&1 | tee lint_output.txt

echo "Linting completed. Output saved to lint_output.txt."

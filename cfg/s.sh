#!/bin/bash

# Define the project directory (adjust the path as necessary)
PROJECT_DIR="cfg-builder"

# Navigate to the project directory
if [ -d "$PROJECT_DIR" ]; then
  echo "Navigating to $PROJECT_DIR..."
  cd "$PROJECT_DIR" || { echo "Failed to navigate to $PROJECT_DIR"; exit 1; }
else
  echo "Directory $PROJECT_DIR does not exist. Please check the path."
  exit 1
fi

# Check if Maven is installed
if ! command -v mvn &> /dev/null; then
  echo "Maven is not installed. Please install Maven and try again."
  exit 1
fi

# Run the Maven clean install command
echo "Running: mvn clean install"
mvn clean install

# Check the build result
if [ $? -eq 0 ]; then
  echo "Build successful!"
else
  echo "Build failed!"
  exit 1
fi

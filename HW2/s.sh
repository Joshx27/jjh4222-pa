#!/bin/bash

echo "Dynamic instrumentation execution start."

if [[ $# -eq 0 ]]; then
    echo "Error: No input file provided"
    exit 1
fi

inputFile=$1

if ! command -v javac &> /dev/null; then
  echo "Error: Java is not installed. Please install Java before running this script."
  exit 1
fi

if ! command -v mvn &> /dev/null; then
  echo "Error: Maven is not installed. Please install Maven before running this script."
  exit 1
fi

mvn test

if [[ $? -ne 0 ]]; then
  echo "Error: Maven testing failed."
  exit 1
fi

mvn clean install

if [[ $? -ne 0 ]]; then
  echo "Error: Maven compilation failed."
  exit 1
fi

java -javaagent:target/hw2-1.0-SNAPSHOT.jar -cp target/hw2-1.0-SNAPSHOT.jar "$inputFile"

if [[ $? -ne 0 ]]; then
  echo "Error: Program execution failed. Please check Input.class for errors."
  exit 1
fi

echo "This program assumes a Input.java file as input and will look for the 'Input' key word in class path when instrumenting. Once complete, results are stored in 'output.txt'."

echo "Dynamic instrumentation execution end."
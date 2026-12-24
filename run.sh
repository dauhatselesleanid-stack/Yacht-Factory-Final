#!/bin/bash
set -e

cd "$(dirname "$0")"

if ! command -v mvn >/dev/null 2>&1; then
    echo "Maven не найден. Установите его командой: brew install maven"
    exit 1
fi

mvn clean package
java -jar target/yacht-factory-1.0.0-jar-with-dependencies.jar

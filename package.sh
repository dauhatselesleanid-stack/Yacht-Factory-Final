#!/bin/bash
set -euo pipefail

cd "$(dirname "$0")"

if ! command -v mvn >/dev/null 2>&1; then
    echo "Maven не найден. Установите его командой: brew install maven"
    exit 1
fi

mvn clean package

artifacts=(
    "target/yacht-factory-1.0.0.jar"
    "target/yacht-factory-1.0.0-jar-with-dependencies.jar"
    "target/yacht-factory-1.0.0-source.zip"
    "target/yacht-factory-1.0.0-distribution.zip"
)

for artifact in "${artifacts[@]}"; do
    if [ ! -f "$artifact" ]; then
        echo "Не создан архив: $artifact"
        exit 1
    fi
    echo "Создан: $artifact"
done

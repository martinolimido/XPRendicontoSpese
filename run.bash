#!/bin/bash

# Posizione assoluta dello script
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
cd "$SCRIPT_DIR"
WOPORT="${1:-51730}"
PROPERTIES_FILE="$SCRIPT_DIR/build.properties"

# 🔧 Funzione per leggere una proprietà da build.properties
read_property() {
  local key="$1"
  awk -F= -v k="$key" '
    $1 ~ "^[[:space:]]*"k"[[:space:]]*$" {
      sub(/^[[:space:]]+/, "", $2);
      sub(/[[:space:]]+$/, "", $2);
      print $2;
      exit;
    }
  ' "$PROPERTIES_FILE"
}

# 🔍 Lettura dinamica da build.properties
PROJECT_NAME=$(read_property project.name)
PRINCIPAL_CLASS=$(read_property principalClass)
JVM_OPTIONS=$(read_property jvmOptions)

# 🔐 Verifica parametri obbligatori
if [[ -z "$PROJECT_NAME" || -z "$PRINCIPAL_CLASS" ]]; then
  echo "❌ Errore: 'project.name' o 'principalClass' non trovati in build.properties"
  exit 1
fi

TARGET_DIR="$SCRIPT_DIR/target"
WOA_DIR="$TARGET_DIR/${PROJECT_NAME}.woa"
EXECUTABLE="$WOA_DIR/${PROJECT_NAME}"

echo "🧹 Pulizia forzata .woa (se presente)..."
rm -rf "$WOA_DIR"

echo "⏳ Compilazione con Maven..."
mvn clean package || {
  echo "❌ Build fallita"
  exit 1
}

export NEXT_ROOT="$WOA_DIR"

echo "🚀 Avvio WebObjects standalone..."
"$EXECUTABLE" \
  $JVM_OPTIONS \
  -Dxplants.controller.enableSubscription=false \
  -Dxtcontroller.subscription.disabled=true \
  -Djava.awt.headless=true \
  -WOPort ${WOPORT} \
  -WOApplicationClassName "$PRINCIPAL_CLASS" \
  -WOAutoOpenInBrowser false \
  -WOMonitorEnabled false \
  -WOAdaptor WODefaultAdaptor \
  -server \
  -XX:+ExitOnOutOfMemoryError \
  -Xms512m \
  -Xmx2048m \
  -XX:+UseG1GC
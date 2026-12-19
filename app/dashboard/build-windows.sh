#!/usr/bin/env bash
set -Eeuo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
DIST="$ROOT/distribucion-windows"
BASE="$DIST/Dashboard-Monitoreo"

# Obtener version desde pom.xml
VERSION="$("$ROOT/mvnw" -q -DforceStdout help:evaluate -Dexpression=project.version)"

if [[ -z "$VERSION" || "$VERSION" == *'$'* ]]; then
    echo "ERROR: No se pudo obtener la version de Maven"
    exit 1
fi

echo "Version del proyecto: $VERSION"

# JAR generado por Maven
JAR="$ROOT/target/dashboard-$VERSION.jar"

# ZIP de pruebas: se sobrescribe en cada compilacion
OUTPUT="$DIST/Dashboard-Monitoreo-Windows.zip"

echo "========================================"
echo " Dashboard - Build Windows"
echo "========================================"

# 1. Verificar requisitos
echo "[1/6] Verificando requisitos..."

for cmd in jar unzip zip grep mktemp; do
    command -v "$cmd" >/dev/null || {
        echo "ERROR: Falta $cmd"
        exit 1
    }
done

[[ -f "$ROOT/pom.xml" ]] || {
    echo "ERROR: No existe pom.xml"
    exit 1
}

[[ -f "$BASE/runtime/bin/java.exe" ]] || {
    echo "ERROR: Falta runtime/bin/java.exe"
    exit 1
}

[[ -f "$BASE/iniciar-dashboard.bat" ]] || {
    echo "ERROR: Falta iniciar-dashboard.bat"
    exit 1
}

[[ -f "$ROOT/src/main/resources/application-windows.properties" ]] || {
    echo "ERROR: Falta application-windows.properties"
    exit 1
}

# 2. Compilar y ejecutar tests
echo "[2/6] Compilando proyecto..."

cd "$ROOT"
./mvnw clean package

[[ -f "$JAR" ]] || {
    echo "ERROR: No se genero el JAR"
    exit 1
}

# 3. Preparar distribucion temporal
echo "[3/6] Preparando distribucion..."

TMP="$(mktemp -d "$DIST/.build-windows.XXXXXXXX")"
trap 'rm -rf "$TMP"' EXIT

mkdir -p "$TMP/Dashboard-Monitoreo/runtime"
mkdir -p "$TMP/config/BOOT-INF/classes"

PACKAGE="$TMP/Dashboard-Monitoreo"

cp "$JAR" "$PACKAGE/dashboard.jar"
cp "$BASE/iniciar-dashboard.bat" "$PACKAGE/"

# Identificacion de la distribucion
printf 'Dashboard de Monitoreo\nVersion: %s\n' "$VERSION" \
    > "$PACKAGE/VERSION.txt"

cp -a "$BASE/runtime/." "$PACKAGE/runtime/"

# 4. Limpiar configuracion de desarrollo
echo "[4/6] Limpiando configuracion..."

cd "$PACKAGE"

if jar tf dashboard.jar | grep -qx \
    'BOOT-INF/classes/application-dev.properties'; then

    zip -q -d dashboard.jar \
        'BOOT-INF/classes/application-dev.properties'
fi

# Reemplazar configuracion general sin perfil dev
zip -q -d dashboard.jar \
    'BOOT-INF/classes/application.properties'

printf 'spring.application.name=dashboard\n' \
    > "$TMP/config/BOOT-INF/classes/application.properties"

cd "$TMP/config"

zip -q "$PACKAGE/dashboard.jar" \
    'BOOT-INF/classes/application.properties'

# Verificaciones de seguridad y dependencias
echo "[5/6] Verificando JAR..."

if jar tf "$PACKAGE/dashboard.jar" | grep -q \
    'BOOT-INF/classes/application-dev.properties'; then

    echo "ERROR: Se detecto configuracion dev"
    exit 1
fi

jar tf "$PACKAGE/dashboard.jar" | grep -qx \
    'BOOT-INF/classes/application-windows.properties' || {
    echo "ERROR: Falta perfil Windows"
    exit 1
}

jar tf "$PACKAGE/dashboard.jar" | grep -Eq \
    'BOOT-INF/lib/h2-[^/]+\.jar' || {
    echo "ERROR: Falta H2"
    exit 1
}

if jar tf "$PACKAGE/dashboard.jar" | grep -Eiq \
    'BOOT-INF/lib/sqlite'; then

    echo "ERROR: SQLite detectado"
    exit 1
fi

unzip -p "$PACKAGE/dashboard.jar" \
    'BOOT-INF/classes/application-windows.properties' |
    grep -Fqx \
    'spring.datasource.url=jdbc:h2:file:./data/dashboarddb' || {
    echo "ERROR: Configuracion H2 incorrecta"
    exit 1
}

if unzip -p "$PACKAGE/dashboard.jar" \
    'BOOT-INF/classes/application.properties' |
    grep -q '^spring.profiles.active='; then

    echo "ERROR: Perfil predeterminado no permitido"
    exit 1
fi

# 6. Generar ZIP
echo "[6/6] Generando paquete Windows..."

cd "$TMP"

zip -qr Dashboard-Monitoreo-Windows.zip Dashboard-Monitoreo/

unzip -tq Dashboard-Monitoreo-Windows.zip >/dev/null

mv Dashboard-Monitoreo-Windows.zip "$OUTPUT"

echo "========================================"
echo " BUILD WINDOWS COMPLETADO"
echo "========================================"
echo "Archivo generado:"
echo "$OUTPUT"
echo "Version compilada: $VERSION"
echo
echo "Pendiente: validar ejecucion en Windows."

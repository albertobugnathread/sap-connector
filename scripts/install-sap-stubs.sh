#!/usr/bin/env bash
set -euo pipefail

# Compiles and installs SAP JCo/IDoc stub JARs to the local Maven repository.
# These stubs provide the minimal API surface needed for compilation.
# For production, replace with real SAP JCo/IDoc JARs from SAP Service Marketplace.

SCRIPT_DIR="$(cd "$(dirname "$0")" && pwd)"
PROJECT_DIR="$(dirname "$SCRIPT_DIR")"
STUBS_DIR="$PROJECT_DIR/stubs"
BUILD_DIR="$PROJECT_DIR/target/stubs-build"

SAPJCO_VERSION="${SAPJCO_VERSION:-3.1.11}"
SAPIDOC_VERSION="${SAPIDOC_VERSION:-3.1.3}"

echo "=== Building SAP JCo/IDoc stub JARs ==="

rm -rf "$BUILD_DIR"
mkdir -p "$BUILD_DIR/sapjco3" "$BUILD_DIR/sapidoc3"

echo "[1/4] Compiling sapjco3 stubs..."
find "$STUBS_DIR/sapjco3" -name '*.java' -print0 | \
    xargs -0 javac -d "$BUILD_DIR/sapjco3" --release 17

echo "[2/4] Packaging sapjco3 stub JAR..."
jar cf "$BUILD_DIR/sapjco3.jar" -C "$BUILD_DIR/sapjco3" .

echo "[3/4] Compiling sapidoc3 stubs..."
find "$STUBS_DIR/sapidoc3" -name '*.java' -print0 | \
    xargs -0 javac -d "$BUILD_DIR/sapidoc3" -cp "$BUILD_DIR/sapjco3.jar" --release 17

echo "[4/4] Packaging sapidoc3 stub JAR..."
jar cf "$BUILD_DIR/sapidoc3.jar" -C "$BUILD_DIR/sapidoc3" .

echo "=== Installing stub JARs to local Maven repository ==="

mvn install:install-file \
    -Dfile="$BUILD_DIR/sapjco3.jar" \
    -DgroupId=com.sap.conn.jco \
    -DartifactId=sapjco3 \
    -Dversion="$SAPJCO_VERSION" \
    -Dpackaging=jar \
    -DgeneratePom=true \
    -q

mvn install:install-file \
    -Dfile="$BUILD_DIR/sapidoc3.jar" \
    -DgroupId=com.sap.conn.idoc \
    -DartifactId=sapidoc3 \
    -Dversion="$SAPIDOC_VERSION" \
    -Dpackaging=jar \
    -DgeneratePom=true \
    -q

echo ""
echo "Done. Stub JARs installed:"
echo "  com.sap.conn.jco:sapjco3:$SAPJCO_VERSION"
echo "  com.sap.conn.idoc:sapidoc3:$SAPIDOC_VERSION"
echo ""
echo "NOTE: For production use, download the real SAP JCo and IDoc libraries"
echo "      from SAP Service Marketplace and reinstall them with the same"
echo "      Maven coordinates."

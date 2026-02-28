#!/usr/bin/env bash
set -euo pipefail

# Installs real SAP JCo and IDoc JAR files into the local Maven repository.
# Usage:
#   ./scripts/install-sap-libs.sh /path/to/sapjco3.jar /path/to/sapidoc3.jar
#
# The JAR files must be downloaded from SAP Service Marketplace:
#   https://support.sap.com/en/product/connectors/jco.html
#   (requires SAP S-user credentials)

SAPJCO_VERSION="${SAPJCO_VERSION:-3.1.11}"
SAPIDOC_VERSION="${SAPIDOC_VERSION:-3.1.3}"

if [ "$#" -lt 2 ]; then
    echo "Usage: $0 <path-to-sapjco3.jar> <path-to-sapidoc3.jar>"
    echo ""
    echo "Downloads available at: https://support.sap.com/en/product/connectors/jco.html"
    exit 1
fi

SAPJCO3_JAR="$1"
SAPIDOC3_JAR="$2"

if [ ! -f "$SAPJCO3_JAR" ]; then
    echo "ERROR: File not found: $SAPJCO3_JAR"
    exit 1
fi

if [ ! -f "$SAPIDOC3_JAR" ]; then
    echo "ERROR: File not found: $SAPIDOC3_JAR"
    exit 1
fi

echo "Installing SAP JCo $SAPJCO_VERSION..."
mvn install:install-file \
    -Dfile="$SAPJCO3_JAR" \
    -DgroupId=com.sap.conn.jco \
    -DartifactId=sapjco3 \
    -Dversion="$SAPJCO_VERSION" \
    -Dpackaging=jar \
    -DgeneratePom=true

echo ""
echo "Installing SAP IDoc $SAPIDOC_VERSION..."
mvn install:install-file \
    -Dfile="$SAPIDOC3_JAR" \
    -DgroupId=com.sap.conn.idoc \
    -DartifactId=sapidoc3 \
    -Dversion="$SAPIDOC_VERSION" \
    -Dpackaging=jar \
    -DgeneratePom=true

echo ""
echo "Done. Real SAP JCo and IDoc libraries installed."
echo "You can now build the connector with: mvn clean package"

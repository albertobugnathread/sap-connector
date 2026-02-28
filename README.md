# SAP IDoc Connector for MuleSoft

Custom MuleSoft connector for SAP IDoc integration, built with the Mule SDK for **Mule Runtime 4.9** and **JDK 17**.

Provides event-driven listening for incoming IDocs from SAP via the SAP Gateway (tRFC), plus operations for sending IDocs and querying IDoc metadata.

## Features

- **IDoc Listener** (`<sap-idoc:idoc-listener>`) — Event-driven source that registers a JCo server with the SAP Gateway and receives incoming IDocs in real-time as XML payloads
- **Send IDoc** (`<sap-idoc:send-idoc>`) — Send an IDoc document to SAP
- **Get IDoc Metadata** (`<sap-idoc:get-idoc-metadata>`) — Retrieve the structure/fields of an IDoc type from the SAP repository
- **Test Connection** (`<sap-idoc:test-connection>`) — Verify SAP connectivity

## Connection Parameters

All SAP connection parameters are configurable in Anypoint Studio:

| Tab | Parameter | JCo Property | Required |
|-----|-----------|--------------|----------|
| **Connection** | Application Server Host | `jco.client.ashost` | Yes |
| **Connection** | System Number | `jco.client.sysnr` | Yes |
| **Connection** | Client | `jco.client.client` | Yes |
| **Connection** | Username | `jco.client.user` | Yes |
| **Connection** | Password | `jco.client.passwd` | Yes |
| **Connection** | Language | `jco.client.lang` | No (default: EN) |
| **Load Balancing** | Message Server Host | `jco.client.mshost` | No |
| **Load Balancing** | Message Server Service | `jco.client.msserv` | No |
| **Load Balancing** | System ID (R3Name) | `jco.client.r3name` | No |
| **Load Balancing** | Logon Group | `jco.client.group` | No |
| **Pool** | Peak Limit | `jco.destination.peak_limit` | No (default: 10) |
| **Pool** | Pool Capacity | `jco.destination.pool_capacity` | No (default: 1) |
| **Pool** | Expiration Time | `jco.destination.expiration_time` | No (default: 120000) |
| **Pool** | Max Get Time | `jco.destination.max_get_client_time` | No (default: 30000) |
| **SNC** | SNC Mode | `jco.client.snc_mode` | No (default: 0) |
| **SNC** | SNC Partner Name | `jco.client.snc_partnername` | No |
| **SNC** | SNC Quality of Protection | `jco.client.snc_qop` | No |
| **SNC** | SNC My Name | `jco.client.snc_myname` | No |
| **SNC** | SNC Library Path | `jco.client.snc_lib` | No |
| **Advanced** | Trace Level | `jco.client.trace` | No (default: 0) |
| **Advanced** | Codepage | `jco.client.codepage` | No |
| **Advanced** | SAP Router | `jco.client.saprouter` | No |

### IDoc Listener Parameters

| Parameter | JCo Property | Required |
|-----------|--------------|----------|
| Gateway Host | `jco.server.gwhost` | Yes |
| Gateway Service | `jco.server.gwserv` | Yes |
| Program ID | `jco.server.progid` | Yes |
| Connection Count | `jco.server.connection_count` | No (default: 2) |
| IDoc Type Filter | — | No |

## Prerequisites

### SAP JCo and IDoc Libraries

This connector requires the proprietary SAP Java Connector (JCo) and IDoc libraries, which must be downloaded from the [SAP Service Marketplace](https://support.sap.com/en/product/connectors/jco.html) (requires SAP S-user credentials):

- **sapjco3.jar** (v3.1.11+) — SAP Java Connector
- **sapidoc3.jar** (v3.1.3+) — SAP IDoc Library
- **Native library** (libsapjco3.so / sapjco3.dll) — platform-specific

Install the real JARs to your local Maven repository:

```bash
./scripts/install-sap-libs.sh /path/to/sapjco3.jar /path/to/sapidoc3.jar
```

For development without SAP JARs, install the stub libraries:

```bash
./scripts/install-sap-stubs.sh
```

### Build Tools

- JDK 17+
- Apache Maven 3.8.7+

## Build

```bash
mvn clean package -Dsurefire.useModulePath=false
```

The Mule extension JAR is generated at `target/sap-idoc-connector-1.0.0-SNAPSHOT-mule-plugin.jar`.

## Test

```bash
mvn test -Dsurefire.useModulePath=false
```

## Usage Example

### IDoc Listener (event-driven)

```xml
<flow name="idoc-listener-flow">
    <sap-idoc:idoc-listener
        config-ref="sap-config"
        gatewayHost="sapgw.example.com"
        gatewayService="sapgw00"
        programId="MULE_IDOC_LISTENER"
        connectionCount="2"
        idocTypeFilter="ORDERS05" />

    <logger level="INFO"
        message="Received IDoc #[attributes.idocNumber] type=#[attributes.idocType]" />

    <!-- payload is the IDoc XML -->
    <file:write path="/idocs/#[attributes.idocNumber].xml" />
</flow>
```

### SAP Configuration

```xml
<sap-idoc:config name="sap-config">
    <sap-idoc:connection
        host="sap.example.com"
        systemNumber="00"
        client="100"
        user="RFC_USER"
        password="secret"
        language="EN" />
</sap-idoc:config>
```

### SAP-side Configuration

1. **SM59**: Create an RFC destination of type TCP/IP with Activation Type "Registered Server Program" and the matching Program ID
2. **WE21**: Create a tRFC port pointing to the RFC destination
3. **WE20**: Configure the partner profile to send IDocs through the port

## Project Structure

```
src/main/java/com/mule/connector/sap/
├── SapIdocExtension.java              # Extension entry point
├── api/                               # Public API models
│   ├── IdocContent.java
│   └── IdocSegment.java
└── internal/
    ├── config/SapConfiguration.java   # Mule configuration
    ├── connection/
    │   ├── SapConnection.java         # Connection wrapper
    │   ├── SapConnectionProvider.java # Connection factory
    │   └── param/                     # Parameter groups
    │       ├── SapClientParameters.java
    │       ├── SapPoolParameters.java
    │       ├── SapSncParameters.java
    │       └── SapAdvancedParameters.java
    ├── source/
    │   ├── IdocEventSource.java       # Event-driven IDoc listener
    │   └── IdocAttributes.java        # IDoc message metadata
    ├── handler/
    │   ├── IdocServerHandler.java     # JCo IDoc handler
    │   ├── IdocHandlerFactory.java    # Handler factory
    │   └── TidHandler.java            # tRFC Transaction ID handler
    ├── operation/
    │   └── SapIdocOperations.java     # Send IDoc, Get Metadata
    ├── provider/
    │   ├── SapDestinationDataProvider.java  # JCo destination SPI
    │   └── SapServerDataProvider.java       # JCo server SPI
    └── error/
        ├── SapErrorType.java
        └── SapErrorTypeProvider.java
```

## License

Proprietary — SAP JCo/IDoc libraries are subject to SAP licensing terms.

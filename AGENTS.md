# AGENTS.md

## Cursor Cloud specific instructions

This is a MuleSoft custom connector (Mule Extension) for SAP IDoc integration, built with the Mule SDK for Mule Runtime 4.9 and JDK 17.

### Build & Test

- **Build**: `mvn clean package -Dsurefire.useModulePath=false`
- **Test**: `mvn test -Dsurefire.useModulePath=false`
- **Compile only**: `mvn clean compile`

The `-Dsurefire.useModulePath=false` flag is required because the `mule-modules-parent` POM injects JPMS module-path arguments into surefire that reference Mule runtime modules not available in unit test scope. Without this flag, test forking fails with `Module org.slf4j not found`.

### SAP JCo Stub Libraries

SAP JCo and IDoc JARs are proprietary and not available on Maven Central. For development, stub JARs providing compilation-only API surfaces are installed to the local Maven repository:

```bash
./scripts/install-sap-stubs.sh
```

This must be run before `mvn compile` if the local Maven repo is empty. The stubs are in `stubs/sapjco3/` and `stubs/sapidoc3/`.

For production use, replace with real SAP JARs via `./scripts/install-sap-libs.sh`.

### Key Architecture Notes

- The connector uses the JCo `DestinationDataProvider` and `ServerDataProvider` SPI pattern (singleton providers registered once per JVM) to supply connection properties to the JCo runtime.
- The `IdocEventSource` registers a JCo IDoc server with the SAP Gateway for event-driven IDoc reception via tRFC.
- The `TidHandler` manages tRFC Transaction IDs for exactly-once delivery.
- Mule SDK annotations are from `org.mule.runtime.extension.api.annotation.*` with `@JavaVersionSupport` from `org.mule.sdk.api.annotation`.

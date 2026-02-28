package com.sap.conn.jco.ext;

public class Environment {
    public static void registerDestinationDataProvider(DestinationDataProvider provider) throws IllegalStateException {}
    public static void unregisterDestinationDataProvider(DestinationDataProvider provider) throws IllegalStateException {}
    public static void registerServerDataProvider(ServerDataProvider provider) throws IllegalStateException {}
    public static void unregisterServerDataProvider(ServerDataProvider provider) throws IllegalStateException {}
    public static boolean isDestinationDataProviderRegistered() { return false; }
    public static boolean isServerDataProviderRegistered() { return false; }
}

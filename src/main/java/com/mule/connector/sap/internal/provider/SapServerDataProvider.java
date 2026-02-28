package com.mule.connector.sap.internal.provider;

import com.sap.conn.jco.ext.Environment;
import com.sap.conn.jco.ext.ServerDataEventListener;
import com.sap.conn.jco.ext.ServerDataProvider;

import java.util.Properties;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Thread-safe singleton provider that supplies SAP server properties to the JCo runtime.
 * JCo requires exactly one ServerDataProvider registered per JVM.
 */
public final class SapServerDataProvider implements ServerDataProvider {

    private static final SapServerDataProvider INSTANCE = new SapServerDataProvider();
    private static final AtomicBoolean REGISTERED = new AtomicBoolean(false);

    private final ConcurrentHashMap<String, Properties> servers = new ConcurrentHashMap<>();
    private volatile ServerDataEventListener eventListener;

    private SapServerDataProvider() {}

    public static SapServerDataProvider getInstance() {
        return INSTANCE;
    }

    public static void registerIfNeeded() {
        if (REGISTERED.compareAndSet(false, true)) {
            try {
                Environment.registerServerDataProvider(INSTANCE);
            } catch (IllegalStateException e) {
                REGISTERED.set(false);
            }
        }
    }

    public void addServer(String name, Properties properties) {
        servers.put(name, properties);
        ServerDataEventListener listener = this.eventListener;
        if (listener != null) {
            listener.updated(name);
        }
    }

    public void removeServer(String name) {
        servers.remove(name);
        ServerDataEventListener listener = this.eventListener;
        if (listener != null) {
            listener.deleted(name);
        }
    }

    @Override
    public Properties getServerProperties(String serverName) {
        return servers.get(serverName);
    }

    @Override
    public void setServerDataEventListener(ServerDataEventListener listener) {
        this.eventListener = listener;
    }

    @Override
    public boolean supportsEvents() {
        return true;
    }
}

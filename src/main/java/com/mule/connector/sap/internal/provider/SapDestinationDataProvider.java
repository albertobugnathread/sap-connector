package com.mule.connector.sap.internal.provider;

import com.sap.conn.jco.ext.DestinationDataEventListener;
import com.sap.conn.jco.ext.DestinationDataProvider;
import com.sap.conn.jco.ext.Environment;

import java.util.Properties;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Thread-safe singleton provider that supplies SAP destination properties to the JCo runtime.
 * JCo requires exactly one DestinationDataProvider registered per JVM.
 */
public final class SapDestinationDataProvider implements DestinationDataProvider {

    private static final SapDestinationDataProvider INSTANCE = new SapDestinationDataProvider();
    private static final AtomicBoolean REGISTERED = new AtomicBoolean(false);

    private final ConcurrentHashMap<String, Properties> destinations = new ConcurrentHashMap<>();
    private volatile DestinationDataEventListener eventListener;

    private SapDestinationDataProvider() {}

    public static SapDestinationDataProvider getInstance() {
        return INSTANCE;
    }

    public static void registerIfNeeded() {
        if (REGISTERED.compareAndSet(false, true)) {
            try {
                Environment.registerDestinationDataProvider(INSTANCE);
            } catch (IllegalStateException e) {
                REGISTERED.set(false);
            }
        }
    }

    public void addDestination(String name, Properties properties) {
        destinations.put(name, properties);
        DestinationDataEventListener listener = this.eventListener;
        if (listener != null) {
            listener.updated(name);
        }
    }

    public void removeDestination(String name) {
        destinations.remove(name);
        DestinationDataEventListener listener = this.eventListener;
        if (listener != null) {
            listener.deleted(name);
        }
    }

    @Override
    public Properties getDestinationProperties(String destinationName) {
        return destinations.get(destinationName);
    }

    @Override
    public void setDestinationDataEventListener(DestinationDataEventListener listener) {
        this.eventListener = listener;
    }

    @Override
    public boolean supportsEvents() {
        return true;
    }
}

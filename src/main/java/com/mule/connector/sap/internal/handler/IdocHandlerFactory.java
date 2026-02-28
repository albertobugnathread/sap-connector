package com.mule.connector.sap.internal.handler;

import com.mule.connector.sap.internal.source.IdocAttributes;
import com.sap.conn.idoc.jco.JCoIDocHandler;
import com.sap.conn.idoc.jco.JCoIDocHandlerFactory;
import com.sap.conn.jco.server.JCoServerContext;
import org.mule.runtime.extension.api.runtime.source.SourceCallback;

import java.io.InputStream;

/**
 * Factory for creating IDoc handler instances.
 * Returns a shared handler that dispatches all received IDocs to the Mule flow.
 */
public class IdocHandlerFactory implements JCoIDocHandlerFactory {

    private final IdocServerHandler handler;

    public IdocHandlerFactory(SourceCallback<InputStream, IdocAttributes> sourceCallback, String idocTypeFilter) {
        this.handler = new IdocServerHandler(sourceCallback, idocTypeFilter);
    }

    @Override
    public JCoIDocHandler getIDocHandler(JCoServerContext serverContext) {
        return handler;
    }
}

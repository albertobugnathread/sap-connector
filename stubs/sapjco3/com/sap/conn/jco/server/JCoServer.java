package com.sap.conn.jco.server;

import com.sap.conn.jco.JCoException;
import com.sap.conn.jco.JCoRepository;

public abstract class JCoServer {
    public abstract void start() throws JCoException;
    public abstract void stop();
    public abstract void setRepository(JCoRepository repository);
    public abstract void setTIDHandler(JCoServerTIDHandler handler);
    public abstract void addServerErrorListener(JCoServerErrorListener listener);
    public abstract void addServerExceptionListener(JCoServerExceptionListener listener);
    public abstract String getProgramID();
    public abstract String getRepositoryDestination();
}

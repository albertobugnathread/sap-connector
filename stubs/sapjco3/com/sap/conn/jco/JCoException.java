package com.sap.conn.jco;

public class JCoException extends Exception {
    public static final int JCO_ERROR_COMMUNICATION = 1;
    public static final int JCO_ERROR_LOGON_FAILURE = 2;
    public static final int JCO_ERROR_SYSTEM_FAILURE = 3;
    public static final int JCO_ERROR_RESOURCE = 4;

    public JCoException(int group, String message) { super(message); }
    public JCoException(int group, String key, String message) { super(message); }
    public JCoException(int group, String key, String message, Throwable cause) { super(message, cause); }
    public int getGroup() { return 0; }
    public String getKey() { return ""; }
}

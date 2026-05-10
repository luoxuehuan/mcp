package com.example.mcp.exception;

public class McpException extends RuntimeException {

    private final int code;

    public McpException(int code, String message) {
        super(message);
        this.code = code;
    }

    public int getCode() {
        return code;
    }

    public static McpException methodNotFound(String method) {
        return new McpException(-32601, "Method not found: " + method);
    }

    public static McpException invalidParams(String message) {
        return new McpException(-32602, "Invalid params: " + message);
    }

    public static McpException internalError(String message) {
        return new McpException(-32603, "Internal error: " + message);
    }

    public static McpException toolNotFound(String toolName) {
        return new McpException(-32603, "Tool not found: " + toolName);
    }
}
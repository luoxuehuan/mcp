package com.example.mcp.dto;

public record McpResponse(
    String jsonrpc,
    Object result,
    Error error,
    String id
) {
    public McpResponse {
        if (jsonrpc == null) jsonrpc = "2.0";
    }

    public record Error(int code, String message) {}

    public static McpResponse error(int code, String message, String id) {
        return new McpResponse("2.0", null, new Error(code, message), id);
    }
}
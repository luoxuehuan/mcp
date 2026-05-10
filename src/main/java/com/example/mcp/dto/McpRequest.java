package com.example.mcp.dto;

public record McpRequest(
    String jsonrpc,
    String method,
    Object params,
    String id
) {
    public McpRequest {
        if (jsonrpc == null) jsonrpc = "2.0";
    }
}
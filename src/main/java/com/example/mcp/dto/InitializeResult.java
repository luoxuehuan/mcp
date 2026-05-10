package com.example.mcp.dto;

public record InitializeResult(
    String protocolVersion,
    Capabilities capabilities,
    ServerInfo serverInfo
) {
    public record Capabilities(
        boolean tools,
        boolean resources,
        boolean prompts
    ) {}

    public record ServerInfo(
        String name,
        String version
    ) {}
}
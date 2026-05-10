package com.example.mcp.dto;

public record Resource(
    String uri,
    String name,
    String description,
    String mimeType
) {}
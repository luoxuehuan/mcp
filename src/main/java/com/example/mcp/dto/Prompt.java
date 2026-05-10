package com.example.mcp.dto;

public record Prompt(
    String name,
    String description,
    String arguments
) {}
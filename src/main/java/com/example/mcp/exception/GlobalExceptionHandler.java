package com.example.mcp.exception;

import com.example.mcp.dto.McpResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(McpException.class)
    public McpResponse handleMcpException(McpException e) {
        log.warn("MCP exception: {} - {}", e.getCode(), e.getMessage());
        return McpResponse.error(e.getCode(), e.getMessage(), null);
    }

    @ExceptionHandler(Exception.class)
    public McpResponse handleGenericException(Exception e) {
        log.error("Unexpected error", e);
        return McpResponse.error(-32603, "Internal error: " + e.getMessage(), null);
    }
}
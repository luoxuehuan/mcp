package com.example.mcp.config;

import com.example.mcp.annotation.McpTool;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class ToolRegistrar {

    private final ToolRegistry toolRegistry;
    private final List<Object> toolInstances;

    public ToolRegistrar(ToolRegistry toolRegistry, List<Object> toolInstances) {
        this.toolRegistry = toolRegistry;
        this.toolInstances = toolInstances;
    }

    @EventListener(ApplicationReadyEvent.class)
    public void registerTools() {
        for (Object instance : toolInstances) {
            if (instance.getClass().isAnnotationPresent(McpTool.class) ||
                hasMcpToolMethods(instance)) {
                toolRegistry.registerToolInstance(instance);
            }
        }
    }

    private boolean hasMcpToolMethods(Object instance) {
        for (var method : instance.getClass().getDeclaredMethods()) {
            if (method.isAnnotationPresent(McpTool.class)) {
                return true;
            }
        }
        return false;
    }
}
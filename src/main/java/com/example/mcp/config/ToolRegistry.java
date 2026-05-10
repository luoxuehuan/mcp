package com.example.mcp.config;

import com.example.mcp.annotation.McpTool;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

import com.example.mcp.dto.Tool;

@Component
public class ToolRegistry {

    private final Map<String, ToolDefinition> tools = new ConcurrentHashMap<>();

    public void registerTool(Object instance, Method method) {
        McpTool tool = method.getAnnotation(McpTool.class);
        if (tool != null) {
            String name = tool.name().isEmpty() ? method.getName() : tool.name();
            tools.put(name, new ToolDefinition(
                name,
                tool.description(),
                tool.inputSchema(),
                instance,
                method
            ));
        }
    }

    public void registerToolInstance(Object instance) {
        for (Method method : instance.getClass().getDeclaredMethods()) {
            if (method.isAnnotationPresent(McpTool.class)) {
                registerTool(instance, method);
            }
        }
    }

    public List<Tool> getTools() {
        return tools.values().stream()
            .map(def -> new Tool(def.name(), def.description(), def.inputSchema()))
            .collect(Collectors.toList());
    }

    public ToolDefinition getTool(String name) {
        return tools.get(name);
    }

    public record ToolDefinition(
        String name,
        String description,
        String inputSchema,
        Object instance,
        Method method
    ) {}
}
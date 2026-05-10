package com.example.mcp.controller;

import com.example.mcp.dto.*;
import com.example.mcp.registry.SseConnectionRegistry;
import com.example.mcp.service.TimeService;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import jakarta.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@RestController
@RequestMapping("/mcp")
public class McpServerController {

    private final TimeController timeController;
    private final TimeService timeService;
    private final SseConnectionRegistry registry;

    // 客户端clientId -> 对应SSE连接的clientId (用于路由响应)
    private final Map<String, String> clientToSseClient = new ConcurrentHashMap<>();

    public McpServerController(TimeController timeController, TimeService timeService, SseConnectionRegistry registry) {
        this.timeController = timeController;
        this.timeService = timeService;
        this.registry = registry;
    }

    @GetMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter createSseConnection(HttpServletRequest request) {
        String sseClientId = UUID.randomUUID().toString();
        SseEmitter emitter = new SseEmitter(Long.MAX_VALUE);

        registry.add(sseClientId, emitter);

        emitter.onCompletion(() -> {
            registry.remove(sseClientId);
            clientToSseClient.entrySet().removeIf(e -> e.getValue().equals(sseClientId));
        });
        emitter.onTimeout(() -> {
            registry.remove(sseClientId);
            clientToSseClient.entrySet().removeIf(e -> e.getValue().equals(sseClientId));
        });
        emitter.onError((Throwable ex) -> {
            registry.remove(sseClientId);
            clientToSseClient.entrySet().removeIf(e -> e.getValue().equals(sseClientId));
        });

        // 发送 endpoint 事件告知客户端 POST URL
        try {
            Map<String, String> endpointData = Map.of("url", "/mcp", "type", "http");
            emitter.send(SseEmitter.event()
                .name("endpoint")
                .data(endpointData));
        } catch (Exception e) {
            emitter.complete();
        }

        return emitter;
    }

    @PostMapping
    @ResponseBody
    public McpResponse handleRequest(@RequestBody McpRequest request, HttpServletRequest httpRequest) {
        String clientId = httpRequest.getHeader("Mcp-Client-Id");
        McpResponse response = new McpResponse();
        response.setId(request.getId());

        try {
            Object result;
            switch (request.getMethod()) {
                case "tools/list" -> result = handleToolsList();
                case "tools/call" -> result = handleToolsCall(request.getParams());
                default -> {
                    response.setError(new McpResponse.Error(-32601, "Method not found"));
                    return response;
                }
            }
            response.setResult(result);

            // 如果客户端有对应的SSE连接，通过SSE发送响应
            if (clientId != null) {
                String sseClientId = clientToSseClient.get(clientId);
                if (sseClientId != null) {
                    registry.sendToClient(sseClientId, response);
                    // 返回null表示已通过SSE响应
                    return null;
                }
            }
        } catch (Exception e) {
            response.setError(new McpResponse.Error(-32603, "Internal error: " + e.getMessage()));
        }

        return response;
    }

    @PostMapping("/connect")
    @ResponseBody
    public Map<String, String> connect(@RequestBody Map<String, String> request) {
        String clientId = request.get("clientId");
        String sseClientId = request.get("sseClientId");
        if (clientId != null && sseClientId != null) {
            clientToSseClient.put(clientId, sseClientId);
            return Map.of("status", "connected");
        }
        return Map.of("error", "invalid request");
    }

    private ToolsResult handleToolsList() {
        Tool timeTool = new Tool(
            "get_current_time",
            "获取当前时间",
            "{\"type\":\"object\",\"properties\":{}}"
        );
        Tool dateTool = new Tool(
            "get_current_date",
            "获取当前日期",
            "{\"type\":\"object\",\"properties\":{}}"
        );
        return new ToolsResult(List.of(timeTool, dateTool));
    }

    private CallToolResult handleToolsCall(Object params) {
        if (params instanceof Map<?, ?> paramsMap) {
            String toolName = (String) paramsMap.get("name");
            if ("get_current_time".equals(toolName)) {
                return new CallToolResult(timeController.getCurrentTime());
            } else if ("get_current_date".equals(toolName)) {
                return new CallToolResult(timeController.getCurrentDate());
            }
        }
        return new CallToolResult("Unknown tool");
    }
}
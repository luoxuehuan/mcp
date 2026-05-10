package com.example.mcp.controller;

import com.example.mcp.config.ToolRegistry;
import com.example.mcp.dto.*;
import com.example.mcp.exception.McpException;
import com.example.mcp.registry.SseConnectionRegistry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import jakarta.servlet.http.HttpServletRequest;
import java.util.*;

@RestController
@RequestMapping("/mcp")
public class McpServerController {

    private static final Logger log = LoggerFactory.getLogger(McpServerController.class);

    private final ToolRegistry toolRegistry;
    private final SseConnectionRegistry registry;

    // 客户端clientId -> 对应SSE连接的clientId
    private final Map<String, String> clientToSseClient = new HashMap<>();

    // SSE连接超时时间 30秒
    private static final long SSE_TIMEOUT = 30_000L;

    public McpServerController(ToolRegistry toolRegistry, SseConnectionRegistry registry) {
        this.toolRegistry = toolRegistry;
        this.registry = registry;
    }

    @GetMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter createSseConnection() {
        String sseClientId = UUID.randomUUID().toString();
        SseEmitter emitter = new SseEmitter(SSE_TIMEOUT);

        registry.add(sseClientId, emitter);
        log.info("SSE connection established: {}", sseClientId);

        emitter.onCompletion(() -> {
            registry.remove(sseClientId);
            clientToSseClient.entrySet().removeIf(e -> e.getValue().equals(sseClientId));
            log.info("SSE connection completed: {}", sseClientId);
        });
        emitter.onTimeout(() -> {
            registry.remove(sseClientId);
            clientToSseClient.entrySet().removeIf(e -> e.getValue().equals(sseClientId));
            log.info("SSE connection timeout: {}", sseClientId);
        });
        emitter.onError((Throwable ex) -> {
            registry.remove(sseClientId);
            clientToSseClient.entrySet().removeIf(e -> e.getValue().equals(sseClientId));
            log.warn("SSE connection error: {} - {}", sseClientId, ex.getMessage());
        });

        // 发送 endpoint 事件
        try {
            Map<String, String> endpointData = Map.of("url", "/mcp", "type", "http");
            emitter.send(SseEmitter.event()
                .name("endpoint")
                .data(endpointData));
        } catch (Exception e) {
            log.error("Failed to send endpoint event: {}", e.getMessage());
            emitter.complete();
        }

        return emitter;
    }

    // 心跳保活 - 每25秒发送一次 ping
    @Scheduled(fixedRate = 25_000)
    public void sendHeartbeat() {
        for (Map.Entry<String, SseEmitter> entry : registry.getAllEmitters()) {
            try {
                entry.getValue().send(SseEmitter.event()
                    .name("ping")
                    .data(""));
            } catch (Exception e) {
                entry.getValue().complete();
            }
        }
    }

    @PostMapping
    @ResponseBody
    public McpResponse handleRequest(@RequestBody McpRequest request, HttpServletRequest httpRequest) {
        String clientId = httpRequest.getHeader("Mcp-Client-Id");
        String method = request.method();

        log.debug("Received request: method={}, id={}", method, request.id());

        try {
            Object result = switch (method) {
                case "initialize" -> handleInitialize();
                case "tools/list" -> handleToolsList();
                case "tools/call" -> handleToolsCall(request.params());
                case "resources/list" -> handleResourcesList();
                case "prompts/list" -> handlePromptsList();
                default -> throw McpException.methodNotFound(method);
            };

            McpResponse response = new McpResponse("2.0", result, null, request.id());

            // 如果有对应SSE连接，通过SSE发送响应
            if (clientId != null) {
                String sseClientId = clientToSseClient.get(clientId);
                if (sseClientId != null) {
                    registry.sendToClient(sseClientId, response);
                    return null;
                }
            }

            return response;
        } catch (McpException e) {
            log.warn("MCP error: {} - {}", method, e.getMessage());
            return McpResponse.error(e.getCode(), e.getMessage(), request.id());
        }
    }

    @PostMapping("/connect")
    @ResponseBody
    public Map<String, String> connect(@RequestBody Map<String, String> request) {
        String clientId = request.get("clientId");
        String sseClientId = request.get("sseClientId");
        if (clientId != null && sseClientId != null) {
            clientToSseClient.put(clientId, sseClientId);
            log.info("Client connected: {} -> {}", clientId, sseClientId);
            return Map.of("status", "connected");
        }
        return Map.of("error", "invalid request");
    }

    private InitializeResult handleInitialize() {
        return new InitializeResult(
            "2024-11-05",
            new InitializeResult.Capabilities(true, true, true),
            new InitializeResult.ServerInfo("time-mcp-server", "1.0.0")
        );
    }

    private ToolsResult handleToolsList() {
        return new ToolsResult(toolRegistry.getTools());
    }

    private CallToolResult handleToolsCall(Object params) {
        if (!(params instanceof Map<?, ?> paramsMap)) {
            throw McpException.invalidParams("params must be an object");
        }

        String toolName = (String) paramsMap.get("name");
        if (toolName == null) {
            throw McpException.invalidParams("missing 'name' parameter");
        }

        ToolRegistry.ToolDefinition tool = toolRegistry.getTool(toolName);
        if (tool == null) {
            throw McpException.toolNotFound(toolName);
        }

        try {
            Object result = tool.method().invoke(tool.instance());
            return new CallToolResult(String.valueOf(result));
        } catch (Exception e) {
            throw McpException.internalError("Tool execution failed: " + e.getMessage());
        }
    }

    private List<Resource> handleResourcesList() {
        // 返回系统资源列表 (当前为空，后续可扩展)
        return List.of(
            new Resource("time://current", "当前时间资源", "提供当前日期时间信息", "text/plain")
        );
    }

    private List<Prompt> handlePromptsList() {
        // 返回可用提示列表 (当前为空，后续可扩展)
        return List.of();
    }
}
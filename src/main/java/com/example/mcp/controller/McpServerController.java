package com.example.mcp.controller;

import com.example.mcp.dto.*;
import com.example.mcp.service.TimeService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/mcp")
public class McpServerController {

    private final TimeController timeController;
    private final TimeService timeService;

    public McpServerController(TimeController timeController, TimeService timeService) {
        this.timeController = timeController;
        this.timeService = timeService;
    }

    @PostMapping
    @ResponseBody
    public McpResponse handleRequest(@RequestBody McpRequest request) {
        McpResponse response = new McpResponse();
        response.setId(request.getId());

        try {
            switch (request.getMethod()) {
                case "tools/list" -> response.setResult(handleToolsList());
                case "tools/call" -> response.setResult(handleToolsCall(request.getParams()));
                default -> response.setError(new McpResponse.Error(-32601, "Method not found"));
            }
        } catch (Exception e) {
            response.setError(new McpResponse.Error(-32603, "Internal error: " + e.getMessage()));
        }

        return response;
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
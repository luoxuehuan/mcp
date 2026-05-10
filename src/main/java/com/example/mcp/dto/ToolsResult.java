package com.example.mcp.dto;

import java.util.List;

public class ToolsResult {
    private List<Tool> tools;

    public ToolsResult() {}
    public ToolsResult(List<Tool> tools) { this.tools = tools; }

    public List<Tool> getTools() { return tools; }
    public void setTools(List<Tool> tools) { this.tools = tools; }
}
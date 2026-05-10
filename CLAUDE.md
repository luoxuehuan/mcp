# MCP Server

基于 Spring Boot 的简单 MCP (Model Context Protocol) 服务器，提供时间查询功能。

## 功能

- `get_current_time` - 获取当前时间
- `get_current_date` - 获取当前日期

## 启动

```bash
mvn spring-boot:run
```

服务运行在 `http://localhost:8080/mcp`

## MCP 协议端点

**POST** `/mcp`

### 方法

**tools/list** - 列出所有可用工具
```json
{"jsonrpc":"2.0","method":"tools/list","id":"1"}
```

**tools/call** - 调用工具
```json
{"jsonrpc":"2.0","method":"tools/call","params":{"name":"get_current_time"},"id":"2"}
```

## Claude Code 配置

在 Claude Code 的 MCP settings 中添加:

```json
{
  "mcpServers": {
    "time-service": {
      "command": "curl",
      "args": ["-X", "POST", "http://localhost:8080/mcp", "-H", "Content-Type: application/json", "-d", "{\"jsonrpc\":\"2.0\",\"method\":\"${METHOD}\",\"params\":${PARAMS},\"id\":\"${ID}\"}"]
    }
  }
}
```

或者使用 SSE (Streamable HTTP) 模式连接。

## 项目结构

```
src/main/java/com/example/mcp/
├── McpApplication.java           # 启动类
├── controller/
│   ├── TimeController.java       # 时间工具
│   └── McpServerController.java  # MCP 协议处理
├── service/
│   └── TimeService.java          # 时间服务
└── dto/
    ├── Tool.java                 # 工具定义
    ├── McpRequest.java           # 请求对象
    ├── McpResponse.java          # 响应对象
    ├── ToolsResult.java          # 工具列表结果
    └── CallToolResult.java       # 工具调用结果
```
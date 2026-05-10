# MCP Server

基于 Spring Boot 的 MCP (Model Context Protocol) 服务器，提供时间查询功能。

## 功能

- **工具调用**: `get_current_time`, `get_current_date`
- **SSE 模式**: 支持长连接流式响应
- **心跳保活**: 每 25 秒发送 ping 保持连接

## 启动

```bash
mvn spring-boot:run
```

服务运行在 `http://localhost:8080`

## MCP 协议端点

**POST** `/mcp` - JSON-RPC 请求

### 支持的方法

| 方法 | 说明 |
|------|------|
| `initialize` | 初始化连接，返回服务器信息 |
| `tools/list` | 列出所有可用工具 |
| `tools/call` | 调用指定工具 |
| `resources/list` | 列出资源 (预留) |
| `prompts/list` | 列出提示 (预留) |

### 示例

**列出工具**:
```bash
curl -X POST http://localhost:8080/mcp \
  -H "Content-Type: application/json" \
  -d '{"jsonrpc":"2.0","method":"tools/list","id":"1"}'
```

**调用工具**:
```bash
curl -X POST http://localhost:8080/mcp \
  -H "Content-Type: application/json" \
  -d '{"jsonrpc":"2.0","method":"tools/call","params":{"name":"get_current_time"},"id":"2"}'
```

**初始化**:
```bash
curl -X POST http://localhost:8080/mcp \
  -H "Content-Type: application/json" \
  -d '{"jsonrpc":"2.0","method":"initialize","id":"0"}'
```

## SSE 端点

**GET** `/mcp/stream` - SSE 长连接

```bash
curl -N http://localhost:8080/mcp/stream
```

## Claude Code 配置

```json
{
  "mcpServers": {
    "time-service": {
      "url": "http://localhost:8080/mcp"
    }
  }
}
```

## 项目结构

```
src/main/java/com/example/mcp/
├── McpApplication.java              # 启动类
├── annotation/
│   └── McpTool.java                  # 工具注解
├── config/
│   ├── ToolRegistry.java            # 工具注册表
│   └── ToolRegistrar.java           # 工具自动注册器
├── controller/
│   └── McpServerController.java     # MCP 协议处理
├── dto/
│   ├── Tool.java                    # 工具定义
│   ├── McpRequest.java              # JSON-RPC 请求
│   ├── McpResponse.java             # JSON-RPC 响应
│   ├── InitializeResult.java        # 初始化结果
│   ├── Resource.java                # 资源定义
│   └── Prompt.java                  # 提示定义
├── exception/
│   ├── McpException.java           # MCP 异常
│   └── GlobalExceptionHandler.java # 全局异常处理
├── registry/
│   └── SseConnectionRegistry.java  # SSE 连接管理
└── service/
    └── TimeService.java            # 时间服务

src/test/java/com/example/mcp/
├── TimeServiceTest.java            # 服务单元测试
└── McpServerControllerTest.java    # 控制器测试
```

## 配置

`application.yml`:

```yaml
server:
  port: 8080

mcp:
  server:
    name: time-mcp-server
    version: 1.0.0
  sse:
    timeout: 30000
    heartbeat-interval: 25000
```

## 添加新工具

1. 在服务类的方法上添加 `@McpTool` 注解:

```java
@Service
public class MyService {

    @McpTool(name = "my_tool", description = "工具描述")
    public String myTool() {
        return "result";
    }
}
```

2. 工具自动注册，`mvn compile` 后即可用

## 测试

```bash
mvn test
```
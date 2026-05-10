package com.example.mcp.controller;

import com.example.mcp.config.ToolRegistry;
import com.example.mcp.dto.*;
import com.example.mcp.registry.SseConnectionRegistry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.Map;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class McpServerControllerTest {

    private MockMvc mockMvc;

    @Mock
    private ToolRegistry toolRegistry;

    @Mock
    private SseConnectionRegistry registry;

    @BeforeEach
    void setUp() {
        McpServerController controller = new McpServerController(toolRegistry, registry);
        mockMvc = MockMvcBuilders.standaloneSetup(controller)
            .build();
    }

    @Test
    void handleRequest_toolsList_shouldReturnTools() throws Exception {
        when(toolRegistry.getTools()).thenReturn(java.util.List.of(
            new Tool("get_current_time", "获取时间", "{}")
        ));

        mockMvc.perform(post("/mcp")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"jsonrpc\":\"2.0\",\"method\":\"tools/list\",\"id\":\"1\"}"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.result.tools").isArray());
    }

    @Test
    void handleRequest_initialize_shouldReturnServerInfo() throws Exception {
        mockMvc.perform(post("/mcp")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"jsonrpc\":\"2.0\",\"method\":\"initialize\",\"id\":\"1\"}"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.result.serverInfo.name").value("time-mcp-server"));
    }

    @Test
    void handleRequest_unknownMethod_shouldReturnError() throws Exception {
        mockMvc.perform(post("/mcp")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"jsonrpc\":\"2.0\",\"method\":\"unknown\",\"id\":\"1\"}"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.error.code").value(-32601));
    }
}
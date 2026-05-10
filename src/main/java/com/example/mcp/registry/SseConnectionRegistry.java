package com.example.mcp.registry;

import org.springframework.stereotype.Component;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class SseConnectionRegistry {

    private final Map<String, SseEmitter> emitters = new ConcurrentHashMap<>();

    public void add(String clientId, SseEmitter emitter) {
        emitters.put(clientId, emitter);
    }

    public void remove(String clientId) {
        emitters.remove(clientId);
    }

    public void sendToClient(String clientId, Object data) {
        SseEmitter emitter = emitters.get(clientId);
        if (emitter != null) {
            try {
                emitter.send(SseEmitter.event()
                    .name("message")
                    .data(data));
            } catch (IOException e) {
                emitter.complete();
                remove(clientId);
            }
        }
    }

    public SseEmitter getEmitter(String clientId) {
        return emitters.get(clientId);
    }

    public Set<Map.Entry<String, SseEmitter>> getAllEmitters() {
        return emitters.entrySet();
    }

    public int getConnectionCount() {
        return emitters.size();
    }
}
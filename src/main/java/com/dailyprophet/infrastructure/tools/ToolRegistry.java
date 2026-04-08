package com.dailyprophet.infrastructure.tools;

import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Registro centrale di tutti i tool agentici disponibili.
 * I tool vengono auto-registrati tramite iniezione della lista da Spring.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ToolRegistry {

    private final List<AgentTool> tools;
    private Map<String, AgentTool> registry;

    @PostConstruct
    void init() {
        registry = tools.stream().collect(Collectors.toMap(AgentTool::name, Function.identity()));
        log.info("ToolRegistry initialized with {} tools: {}", registry.size(), registry.keySet());
    }

    public ToolResult invoke(String toolName, Map<String, Object> input) {
        AgentTool tool = registry.get(toolName);
        if (tool == null) {
            return ToolResult.fail("Tool non trovato: " + toolName);
        }
        try {
            return tool.execute(input != null ? input : Map.of());
        } catch (Exception e) {
            log.error("Tool '{}' failed with exception: {}", toolName, e.getMessage(), e);
            return ToolResult.fail(e.getMessage());
        }
    }

    public boolean has(String toolName) {
        return registry.containsKey(toolName);
    }
}

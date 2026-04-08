package com.dailyprophet.infrastructure.tools;

import java.util.Map;

/**
 * Risultato dell'esecuzione di un tool agentico.
 *
 * @param success true se il tool ha completato senza errori
 * @param output  output strutturato del tool (può essere vuoto ma mai null)
 * @param error   messaggio di errore (null se success=true)
 */
public record ToolResult(
    boolean success,
    Map<String, Object> output,
    String error
) {
    public static ToolResult ok(Map<String, Object> output) {
        return new ToolResult(true, output, null);
    }

    public static ToolResult fail(String error) {
        return new ToolResult(false, Map.of(), error);
    }
}

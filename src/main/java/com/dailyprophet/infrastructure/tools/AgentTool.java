package com.dailyprophet.infrastructure.tools;

import java.util.Map;

/**
 * Contratto per tutti i tool agentici locali.
 */
public interface AgentTool {

    /** Nome univoco del tool, usato nel piano generato dal Planner. */
    String name();

    /**
     * Esegue il tool con l'input fornito.
     *
     * @param input payload di input (può essere vuoto)
     * @return risultato dell'esecuzione
     */
    ToolResult execute(Map<String, Object> input);
}

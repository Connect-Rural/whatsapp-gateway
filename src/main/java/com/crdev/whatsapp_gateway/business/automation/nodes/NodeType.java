package com.crdev.whatsapp_gateway.business.automation.nodes;

public enum NodeType {
    /** Entry point — fires when a message is received. */
    TRIGGER,
    /** Evaluates a boolean condition; routes to true/false branch. */
    CONDITION,
    /** Executes an action (e.g. send a WhatsApp message). */
    ACTION
}

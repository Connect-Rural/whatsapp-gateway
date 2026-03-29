package com.crdev.whatsapp_gateway.business.automation.nodes;

public enum NodeType {
    /** Entry point — fires when a message is received. */
    TRIGGER,
    /** Evaluates a boolean condition; routes to true/false branch. */
    CONDITION,
    /** Executes an action (e.g. send a WhatsApp message). */
    ACTION,
    /**
     * Pauses the workflow and waits for the user's next message.
     * The workflow resumes at the node connected after this one
     * when the user sends another message.
     */
    WAIT_FOR_INPUT
}

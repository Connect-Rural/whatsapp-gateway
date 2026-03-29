package com.crdev.whatsapp_gateway.business.automation.nodes;

/**
 * Discriminates what kind of event fires a TRIGGER node.
 *
 * <ul>
 *   <li>{@code MESSAGE_RECEIVED}      — any inbound text/media message.</li>
 *   <li>{@code MESSAGE_STATUS_UPDATED} — a delivery status change (DELIVERED, READ, FAILED).</li>
 *   <li>{@code KEYWORD_EXACT}          — fires only when the message text matches a keyword
 *                                        exactly (case-insensitive), replacing the common
 *                                        TRIGGER → CONDITION(equals) pattern with a single node.</li>
 * </ul>
 */
public enum TriggerType {
    MESSAGE_RECEIVED,
    MESSAGE_STATUS_UPDATED,
    KEYWORD_EXACT
}

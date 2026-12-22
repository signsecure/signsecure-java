package com.signsecure.model;

import java.time.OffsetDateTime;
import java.util.List;

/**
 * Response from sending a reminder
 * ({@code POST /envelopes/{envelopeId}/recipients/{recipientId}/reminders}).
 *
 * @param message        a human-readable status message
 * @param recipientId    the recipient id the reminder was sent to
 * @param recipientEmail the recipient's email
 * @param remindersSent  total email reminders queued
 * @param recipientPhone optional phone number
 * @param deliveries per-channel queue outcomes
 * @param resendAvailableAt earliest time the invitation can be sent again
 */
public record SendReminderResponse(
        String message,
        String recipientId,
        String recipientEmail,
        Integer remindersSent,
        String recipientPhone,
        List<Delivery> deliveries,
        OffsetDateTime resendAvailableAt
) {
    public record Delivery(String channel, String status) {}

    public SendReminderResponse(String message, String recipientId, String recipientEmail, Integer remindersSent) {
        this(message, recipientId, recipientEmail, remindersSent, null, List.of(), null);
    }
}

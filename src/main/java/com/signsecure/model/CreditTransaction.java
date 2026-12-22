package com.signsecure.model;

import com.fasterxml.jackson.annotation.JsonAlias;
import java.time.OffsetDateTime;

/**
 * A single credit transaction ({@code GET /credits/transactions}).
 *
 * @param id              the transaction id
 * @param type            the transaction type
 * @param amount          the credit amount
 * @param balanceAfter    the balance after this transaction, or null when hidden
 * @param reason          a machine-oriented reason code
 * @param description     a human-readable description
 * @param documentId      the related envelope id, if any
 * @param signatureMethod the related signature method, if any (raw string)
 * @param source          the transaction source
 * @param createdAt       creation timestamp
 */
public record CreditTransaction(
        String id,
        CreditTransactionType type,
        Double amount,
        Double balanceAfter,
        String reason,
        String description,
        @JsonAlias("envelopeId") String documentId,
        String signatureMethod,
        CreditSource source,
        OffsetDateTime createdAt
) {
    public String envelopeId() { return documentId; }
}

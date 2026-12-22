package com.signsecure;

import com.signsecure.http.Json;
import com.signsecure.model.*;
import org.junit.jupiter.api.Test;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class ModelContractTest {
    @Test void memberLedgerAndUsage() throws Exception {
        CreditBalance balance = Json.MAPPER.readValue("""
            {"context":"workspace_member","allocatedCredits":10,"usedAllocatedCredits":0,"remainingCredits":10}
            """, CreditBalance.class);
        assertTrue(balance.isOrganizationMember());
        assertEquals(0d, balance.used());
        assertEquals(10d, balance.remainingCredits());
        CreditTransaction transaction = Json.MAPPER.readValue("""
            {"documentId":"doc","balanceAfter":null}
            """, CreditTransaction.class);
        assertEquals("doc", transaction.envelopeId());
        assertNull(transaction.balanceAfter());
        CreditUsage usage = Json.MAPPER.readValue("""
            {"period":{"startDate":"2026-01-01","endDate":null},"breakdown":{"stamp":3,"document_signing":1}}
            """, CreditUsage.class);
        assertNull(usage.period().endDate());
        assertEquals(2026, usage.period().startDate().getYear());
        assertEquals(3d, usage.breakdown().byReason().get("stamp"));
        assertEquals(1d, usage.breakdown().documentSigning());
    }

    @Test void templateFieldsKeepTheirAssignment() {
        var body = CreateTemplateRequest.builder("NDA", "nda.pdf")
                .formFields(List.of(Map.of("id", "f", "fieldKey", "ok", "type", "checkbox",
                        "assignee", Map.of("type", "sender_prefill"), "defaultValue", false))).build();
        assertEquals("sender_prefill", Json.MAPPER.valueToTree(body).at("/formFields/0/assignee/type").asText());
        var clear = new UpdateTemplateRequest(null, null, null, null, null, List.of());
        assertTrue(Json.MAPPER.valueToTree(clear).at("/formFields").isArray());
    }

    @Test void workflowDispatchAndTemplateValues() throws Exception {
        WorkflowModels.Run run = Json.MAPPER.readValue("""
            {"dispatch":{"attempted":true,"success":false,"error":"approval required"}}
            """, WorkflowModels.Run.class);
        assertFalse(run.dispatch().success());
        var body = new CreateEnvelopeFromTemplateRequest("Contract", List.of(new RecipientMapping("signer", "Jay")),
                null, List.of(new TemplatePrefillValue("id", "key", false)));
        assertEquals("false", Json.MAPPER.valueToTree(body).at("/prefillValues/0/value").toString());
    }
}

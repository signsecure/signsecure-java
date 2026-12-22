import com.signsecure.SignSecureClient;
import com.signsecure.SignSecureConfig;
import com.signsecure.model.AddRecipientsRequest;
import com.signsecure.model.AddRecipientsResponse;
import com.signsecure.model.CreateEnvelopeRequest;
import com.signsecure.model.CreateEnvelopeResponse;
import com.signsecure.model.EmailNotificationPreference;
import com.signsecure.model.FieldType;
import com.signsecure.model.FormFieldInput;
import com.signsecure.model.RecipientInput;
import com.signsecure.model.RecipientRole;
import com.signsecure.model.SaveFieldsRequest;
import com.signsecure.model.SaveFieldsResponse;
import com.signsecure.model.SendEnvelopeResponse;
import com.signsecure.model.SignatureMethod;
import com.signsecure.model.SigningProgress;
import com.signsecure.model.WorkflowConfig;
import com.signsecure.model.WorkflowMode;

import java.nio.file.Path;
import java.util.List;

/**
 * Full signing workflow: create + upload PDF -> add recipients -> add fields -> send -> poll.
 *
 * <p>Requires {@code SIGNSECURE_API_KEY}, {@code SIGNER_EMAIL} and a
 * {@code contract.pdf} in the working directory.</p>
 */
public final class FullSigningWorkflow {

    public static void main(String[] args) {
        String email = System.getenv("SIGNER_EMAIL");
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("Set SIGNER_EMAIL to a test address you control");
        }
        SignSecureClient client = SignSecureClient.builder()
                .baseUrl(System.getenv().getOrDefault("SIGNSECURE_BASE_URL", SignSecureConfig.DEFAULT_BASE_URL))
                .build();
        Path pdf = Path.of("contract.pdf");

        // 1 + 2. Create the envelope and upload its PDF in one call (createAndUpload wraps the
        //        presigned S3 POST: fields first, file last, expects 204).
        CreateEnvelopeRequest createReq = CreateEnvelopeRequest.builder("contract.pdf")
                .title("Master Services Agreement")
                .workflow(WorkflowConfig.builder()
                        .mode(WorkflowMode.SEQUENTIAL)
                        .emailNotifications(EmailNotificationPreference.ALL)
                        .build())
                .build();
        CreateEnvelopeResponse created = client.envelopes().createAndUpload(pdf, createReq);
        String envelopeId = created.id();
        System.out.println("Created + uploaded envelope " + envelopeId);

        // 3. Add a recipient.
        AddRecipientsResponse recipients = client.recipients().add(envelopeId,
                new AddRecipientsRequest(List.of(
                        RecipientInput.builder("Jane Doe")
                                .email(email)
                                .role(RecipientRole.SIGNER)
                                .signatureMethod(SignatureMethod.ELECTRONIC)
                                .build())));
        String recipientId = recipients.recipients().get(0).id();
        System.out.println("Added recipient " + recipientId);

        // 4. Add form fields.
        SaveFieldsResponse saved = client.formFields().save(envelopeId,
                new SaveFieldsRequest(List.of(
                        FormFieldInput.builder(FieldType.SIGNATURE, "sig-1", 1, 100, 650, 200, 50)
                                .recipientId(recipientId).required(true).build(),
                        FormFieldInput.builder(FieldType.DATE, "date-1", 1, 320, 650, 120, 30)
                                .recipientId(recipientId).build())));
        System.out.println("Saved " + saved.total() + " fields");

        // 5. Send for signing.
        SendEnvelopeResponse sent = client.envelopes().send(envelopeId);
        System.out.println("Sent; status = " + sent.status());

        // 6. Poll progress.
        SigningProgress progress = client.envelopes().getStatus(envelopeId);
        System.out.printf("%.0f%% complete (%d/%d)%n",
                progress.percentage(), progress.completedCount(), progress.totalRecipients());
    }
}

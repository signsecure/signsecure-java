package com.signsecure.resource;

import com.fasterxml.jackson.core.type.TypeReference;
import com.signsecure.http.HttpTransport;
import com.signsecure.model.WorkflowModels;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

/** Reusable, versioned workflow definitions and launches. */
public final class WorkflowsResource {
    private final HttpTransport transport;
    public WorkflowsResource(HttpTransport transport) { this.transport = transport; }
    private static String enc(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8).replace("+", "%20");
    }
    public List<WorkflowModels.Definition> list() {
        return transport.get("/workflows", null, WorkflowModels.ListResponse.class).items();
    }
    public Map<String, Object> create(Map<String, Object> request) {
        return transport.post("/workflows", request, new TypeReference<Map<String, Object>>() {});
    }
    public WorkflowModels.Definition get(String id) {
        return transport.get("/workflows/" + enc(id), null, WorkflowModels.Definition.class);
    }
    public WorkflowModels.Definition update(String id, Map<String, Object> request) {
        return transport.patch("/workflows/" + enc(id), request, WorkflowModels.Definition.class);
    }
    public WorkflowModels.Version publish(String id) {
        return transport.post("/workflows/" + enc(id) + "/publish", null, WorkflowModels.Version.class);
    }
    public WorkflowModels.Run run(String id, Map<String, Object> request) {
        return transport.post("/workflows/" + enc(id) + "/runs", request, WorkflowModels.Run.class);
    }
}

package com.roconmachine.governance.id.config;

import com.roconmachine.governance.id.model.GovernanceId;
import com.roconmachine.governance.id.model.NodeIdentity;
import org.springframework.boot.actuate.endpoint.annotation.Endpoint;
import org.springframework.boot.actuate.endpoint.annotation.ReadOperation;

import java.util.LinkedHashMap;
import java.util.Map;

/** {@code /actuator/governanceid}: shows the active ID settings. Contains no secret material. */
@Endpoint(id = "governanceid")
public class GovernanceIdEndpoint {

    private final NodeIdentity identity;
    private final GovernanceIdProperties properties;

    public GovernanceIdEndpoint(NodeIdentity identity, GovernanceIdProperties properties) {
        this.identity = identity;
        this.properties = properties;
    }

    @ReadOperation
    public Map<String, Object> info() {
        Map<String, Object> info = new LinkedHashMap<>();
        info.put("serviceId", identity.serviceId());
        info.put("instanceId", identity.instanceId());
        info.put("instanceIdEnv", properties.instanceIdEnv());
        info.put("uuidVersion", properties.uuidVersion());
        info.put("separator", GovernanceId.SEPARATOR);
        return info;
    }
}

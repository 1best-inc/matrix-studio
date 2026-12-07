package io.matrix.plugin.infra.http;

import lombok.Builder;
import lombok.Data;
import lombok.Singular;

import java.util.HashMap;
import java.util.Map;

@Data
@Builder
public class ExecuteGqlReq {
    private String api;
    @Singular("var")
    private Map<String, Object> vars;

    public void putVariable(String key, Object value) {
        if (this.vars == null) {
            this.vars = new HashMap<>();
        }
        try {
            this.vars.put(key, value);
        } catch (UnsupportedOperationException e) {
            this.vars = new HashMap<>(this.vars);
            this.vars.put(key, value);
        }
    }
    
    public ExecuteGqlReq() {}
    
    public ExecuteGqlReq(String api, Map<String, Object> vars) {
        this.api = api;
        this.vars = vars;
    }

    public static ExecuteGqlReq of(ClientConfig.ApiDefine apiDefine) {
        Map<String, Object> vars = apiDefine.getVariables();
        if (vars == null) {
            vars = new HashMap<>();
        }
        return ExecuteGqlReq.builder()
                .api(apiDefine.getQuery())
                .vars(vars)
                .build();
    }
}

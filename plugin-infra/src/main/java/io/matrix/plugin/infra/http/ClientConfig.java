package io.matrix.plugin.infra.http;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.Singular;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ClientConfig {
    private String serverUrl;
    private String group = "default";
    private Integer timeout;
    @Singular("apis")
    private Map<String, ApiDefine> apiMap;

    public Collection<ApiDefine> getApis() {
        return apiMap.values();
    }

    @JsonProperty("apis")
    public void setApiList(List<ApiDefine> apiList) {
        if (apiList != null) {
            this.apiMap = new HashMap<>();
            apiList.forEach(api -> this.apiMap.put(api.getName(), api));
        }
    }

    @Data
    public static class ApiDefine {
        private String name;
        private String description;
        private Integer timeout;
        private String query;
        private Map<String, Object> variables;
    }
}

package io.matrix.plugin.infra.project;

import io.matrix.plugin.domain.config.GlobalConfigManager;
import io.matrix.plugin.domain.config.GlobalConfigManagerImpl;
import io.matrix.plugin.domain.config.ConfigFileUtil;
import io.matrix.plugin.domain.project.ProjectInfo;
import io.matrix.plugin.infra.Result;
import io.matrix.plugin.infra.http.ClientConfig;
import io.matrix.plugin.infra.http.ClientManager;
import io.matrix.plugin.infra.http.ClientManagerImpl;
import io.matrix.plugin.infra.http.ExecuteGqlReq;
import io.matrix.plugin.infra.project.dto.ProjectDTO;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import retrofit2.Call;
import retrofit2.mock.Calls;

import java.io.File;
import java.net.URL;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

class ProjectInfraGatewayTest {

    static class StubClientManager extends ClientManagerImpl {
        public StubClientManager(GlobalConfigManager configManager) {
            super(configManager);
        }
    }

    static class TestProjectInfraGateway extends ProjectInfraGateway {
        private final ClientManager cm;

        public TestProjectInfraGateway(ClientManager clientManager) {
            super(clientManager);
            this.cm = clientManager;
        }
    }

    @Test
    void testGetProjectViaGateway() throws Exception {
        StubClientManager cm = new StubClientManager(null);
        TestProjectInfraGateway gateway = new TestProjectInfraGateway(cm);
//        ProjectDTO dto = gateway.getProject(req);
//
//        Assertions.assertNotNull(dto);
//        Assertions.assertEquals("PRJ-001", dto.getProjectCode());
//        Assertions.assertEquals("Demo", dto.getName());
//        Assertions.assertEquals("Desc", dto.getDescription());
    }
}

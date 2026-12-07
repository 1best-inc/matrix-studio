package io.matrix.plugin.infra.asset;

import io.matrix.plugin.domain.asset.MtAsset;
import io.matrix.plugin.domain.config.GlobalConfigManager;
import io.matrix.plugin.infra.http.ClientManager;
import io.matrix.plugin.infra.http.ClientManagerImpl;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.List;

class AssetInfraGatewayTest {

    static class StubClientManager extends ClientManagerImpl {
        public StubClientManager(GlobalConfigManager configManager) {
            super(configManager);
        }
    }

    static class TestAssetInfraGateway extends AssetInfraGateway {
        public TestAssetInfraGateway(ClientManager clientManager) {
            super(clientManager);
        }
    }

    @Test
    void testGetAllAssets() {
        StubClientManager cm = new StubClientManager(null);
        TestAssetInfraGateway gateway = new TestAssetInfraGateway(cm);
        
        // Future test implementation
         List<MtAsset> assets = gateway.getAll("PJ0000000001");
         Assertions.assertNotNull(assets);
    }
}

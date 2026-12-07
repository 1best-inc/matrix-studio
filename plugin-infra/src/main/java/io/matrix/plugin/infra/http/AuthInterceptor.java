package io.matrix.plugin.infra.http;

import io.matrix.plugin.domain.config.GlobalConfigManager;
import okhttp3.Interceptor;
import okhttp3.Response;

import java.io.IOException;

public final class AuthInterceptor implements Interceptor {
    private final GlobalConfigManager configManager;

    public AuthInterceptor(GlobalConfigManager configManager) {
        this.configManager = configManager;
    }

    @Override
    public Response intercept(Chain chain) throws IOException {
        return chain.call().execute();
    }
}

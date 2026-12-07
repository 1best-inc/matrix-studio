package io.matrix.plugin.infra.http;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.matrix.plugin.domain.config.ConfigFileUtil;
import io.matrix.plugin.domain.config.GlobalConfigManager;
import io.matrix.plugin.infra.Result;
import okhttp3.OkHttpClient;
import retrofit2.Call;
import retrofit2.Retrofit;
import retrofit2.converter.jackson.JacksonConverterFactory;

import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.net.JarURLConnection;
import java.net.URL;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.Map;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;

public abstract class ClientManagerImpl implements ClientManager {
    private static final ObjectMapper objectMapper = new ObjectMapper();
    private volatile GraphqlClient clientAdapter;
    private volatile Retrofit retrofit;
    private Map<String, ClientConfig.ApiDefine> gqlMap;

    static {
        objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
    }

    public static ObjectMapper getObjectMapper() {
        return objectMapper;
    }

    public ClientManagerImpl(GlobalConfigManager configManager) {
        this.clientAdapter = createClientAdapter(configManager);
        this.loadGqlConfig(configManager);
    }

    private void loadGqlConfig(GlobalConfigManager configManager) {
        gqlMap = new HashMap<>();
        try {
            URL url = this.getClass().getClassLoader().getResource("gql");
            if (url != null) {
                if ("file".equals(url.getProtocol())) {
                    File dir = new File(url.toURI());
                    File[] files = dir.listFiles((d, name) ->
                            ConfigFileUtil.getConfigSuffixes().stream().anyMatch(name::endsWith));
                    if (files != null) {
                        for (File file : files) {
                            try (InputStream is = new FileInputStream(file)) {
                                processConfig(is);
                            }
                        }
                    }
                } else if ("jar".equals(url.getProtocol())) {
                    JarURLConnection conn = (JarURLConnection) url.openConnection();
                    try (JarFile jar = conn.getJarFile()) {
                        Enumeration<JarEntry> entries = jar.entries();
                        while (entries.hasMoreElements()) {
                            JarEntry entry = entries.nextElement();
                            String name = entry.getName();
                            if (name.startsWith("gql/") && !entry.isDirectory() &&
                                    ConfigFileUtil.getConfigSuffixes().stream().anyMatch(name::endsWith)) {
                                try (InputStream is = jar.getInputStream(entry)) {
                                    processConfig(is);
                                }
                            }
                        }
                    }
                }
            }
        } catch (Exception e) {
            // ignore
            e.printStackTrace();
        }
    }

    private void processConfig(InputStream is) {
        ClientConfig config = ConfigFileUtil.loadConfig(is, ClientConfig.class);
        if (config != null && config.getApiMap() != null) {
            String group = config.getGroup();
            config.getApiMap().forEach((key, api) -> {
                String fullKey = String.format("%s.%s", group, key);
                gqlMap.put(fullKey, api);
            });
        }
    }

    private GraphqlClient createClientAdapter(GlobalConfigManager configManager) {
        OkHttpClient okHttpClient = new OkHttpClient.Builder()
//                .addInterceptor(new AuthInterceptor(configManager))
                .build();
        this.retrofit = createRetrofit(okHttpClient, JacksonConverterFactory.create(objectMapper));
        return retrofit.create(GraphqlClient.class);
    }

    private Retrofit createRetrofit(okhttp3.Call.Factory callFactory, retrofit2.Converter.Factory converterFactory) {
        return (new Retrofit.Builder())
                .callFactory(callFactory)
                .baseUrl("http://localhost:8080/")
                .addConverterFactory(converterFactory)
                .build();
    }

    @Override
    public ExecuteGqlReq of(String apiName) {
        return of("default", apiName);
    }

    @Override
    public ExecuteGqlReq of(String group, String apiName) {
        ClientConfig.ApiDefine apiDefine = gqlMap.get(String.format("%s.%s", group, apiName));
        return ExecuteGqlReq.of(apiDefine);
    }

    @Override
    public Call<Result> execute(ExecuteGqlReq req) {
        return clientAdapter.execute(req);
    }

    @Override
    public <T> T createClient(Class<T> clientClazz) {
        return retrofit.create(clientClazz);
    }
}

package io.matrix.plugin.domain.config;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;
import com.fasterxml.jackson.dataformat.yaml.YAMLGenerator;
import com.fasterxml.jackson.dataformat.yaml.YAMLMapper;
import io.matrix.plugin.domain.config.model.FormalYamlFile;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.List;

public class ConfigFileUtil {
    private static final ObjectMapper yamlMapper;
    private static final ObjectMapper jsonMapper;
    private static final List<String> configSuffixes;
    private static final List<String> configDirs;

    static {
        YAMLFactory yamlFactory = new YAMLFactory()
                .enable(YAMLGenerator.Feature.MINIMIZE_QUOTES);
        yamlMapper = new YAMLMapper(yamlFactory);
        yamlMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

        configSuffixes = List.of(".yml", ".yaml");
        configDirs = List.of("/.matrix/", "/src/main/resources/");

        jsonMapper = new ObjectMapper();
        jsonMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
    }

    public static List<String> getConfigDirs() {
        return configDirs;
    }

    public static List<String> getConfigSuffixes() {
        return configSuffixes;
    }

    public static ObjectMapper getYamlMapper() {
        return yamlMapper;
    }

    public static <T> T loadConfig(String path, Class<T> clazz) {
        try {
            return yamlMapper.readValue(new FileInputStream(path), clazz);
        } catch (IOException e) {
            return null;
        }
    }

    public static <T> T loadConfig(java.io.InputStream inputStream, Class<T> clazz) {
        try {
            return yamlMapper.readValue(inputStream, clazz);
        } catch (IOException e) {
            return null;
        }
    }

    public static <T> T parseYaml(String yaml, Class<T> clazz) {
        try {
            return yamlMapper.readValue(yaml, clazz);
        } catch (IOException e) {
            return null;
        }
    }

    public static <T> T parseJson(String json, Class<T> clazz) {
        try {
            return jsonMapper.readValue(json, clazz);
        } catch (IOException e) {
            return null;
        }
    }

    public static String toYaml(Object value) {
        try {
            return yamlMapper.writeValueAsString(value);
        } catch (IOException e) {
            return null;
        }
    }

    public static final FormalYamlFile loadEnterpriseConfig(String path) {
        try {
            return yamlMapper.readValue(new FileInputStream(path), FormalYamlFile.class);
        } catch (IOException e) {
            return null;
        }
    }
}

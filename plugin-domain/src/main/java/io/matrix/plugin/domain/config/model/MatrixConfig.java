package io.matrix.plugin.domain.config.model;

import lombok.Data;

@Data
public class MatrixConfig {

    private String server;

    private ProjectConfig project;

    private ApplicationConfig application;
}

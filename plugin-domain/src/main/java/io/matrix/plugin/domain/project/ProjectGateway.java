package io.matrix.plugin.domain.project;

import java.util.List;

/**
 * @author Matrix Studio
 * @version 1.0.0
 * @date 2024/6/29
 * @description 描述
 */
public interface ProjectGateway {

    List<ProjectInfo> listProject(String name, int page, int size);
}

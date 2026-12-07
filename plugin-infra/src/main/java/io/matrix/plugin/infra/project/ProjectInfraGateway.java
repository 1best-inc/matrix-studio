package io.matrix.plugin.infra.project;

import io.matrix.plugin.domain.project.ProjectGateway;
import io.matrix.plugin.domain.project.ProjectInfo;
import io.matrix.plugin.infra.http.ClientManager;
import io.matrix.plugin.infra.http.ExecuteGqlReq;
import io.matrix.plugin.infra.project.convertor.ProjectInfraConvertor;
import io.matrix.plugin.infra.project.dto.ProjectDTO;
import io.matrix.plugin.infra.project.request.ListProjectReq;

import java.util.List;
import java.util.function.Function;

public abstract class ProjectInfraGateway implements ProjectGateway {
    private final ProjectInfraConvertor projectInfraConvertor = ProjectInfraConvertor.INSTANCE;
    private final ClientManager clientManager;

    public ProjectInfraGateway(ClientManager clientManager) {
        this.clientManager = clientManager;
    }

    @Override
    public List<ProjectInfo> listProject(String name, int page, int size) {
        ExecuteGqlReq req = clientManager.of("listProject");
        req.putVariable("input", ListProjectReq.of());
        Function<ProjectDTO, ProjectInfo> mapper = projectInfraConvertor::convert;
        return clientManager.executeList(req, "listProject", ProjectDTO.class, mapper);
    }
}

package io.matrix.plugin.infra.project.request;

import lombok.Data;

@Data
public class ListProjectReq {

    public static ListProjectReq of() {
        ListProjectReq req = new ListProjectReq();
        return req;
    }
}

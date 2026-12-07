package io.matrix.plugin.infra;

import lombok.Data;

import java.util.List;

@Data
public class PageInfo<T> {
    private int total;
    private int page;
    private int size;
    private List<T> data;
}

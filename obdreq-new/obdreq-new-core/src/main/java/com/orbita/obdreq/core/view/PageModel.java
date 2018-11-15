package com.orbita.obdreq.core.view;

import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
public class PageModel<T> implements Serializable {

    public static final Integer DEFAULT_PAGE_SIZE = 10;
    public static final Integer DEFAULT_PAGE_NUMBER = 0;

    private Integer pageSize = DEFAULT_PAGE_SIZE;
    private Integer pageNumber = DEFAULT_PAGE_NUMBER;
    private Integer totalElements = 0;
    private Integer totalPages = 0;
    private List<T> elements = new ArrayList<>();

    public Boolean getIsFirstPage() {
        return pageNumber != null && pageNumber == 0;
    }

    public Boolean getIsLastPage() {
        return pageNumber != null && totalPages != null && (pageNumber == totalPages - 1 || totalPages == 0);
    }

    public PageModel() {
    }

    public PageModel(Integer pageSize, Integer pageNumber, Integer totalElements) {
        this.pageSize = pageSize;
        this.pageNumber = pageNumber;
        this.totalElements = totalElements;
        this.totalPages = totalElements % pageSize > 0 ? totalElements / pageSize + 1 : totalElements / pageSize;
    }

    public PageModel(Integer pageSize, Integer pageNumber, Integer totalElements, List<T> elements) {
        this.pageSize = pageSize;
        this.pageNumber = pageNumber;
        this.totalElements = totalElements;
        this.totalPages = totalElements % pageSize > 0 ? totalElements / pageSize + 1 : totalElements / pageSize;
        this.elements = elements;
    }
}

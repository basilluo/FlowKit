package com.basil.flow.common.base.model;

import lombok.Data;

import java.io.Serializable;

@Data
public class PageModel<T> implements Serializable {

    private static final long serialVersionUID = 1L;

    private T list;
    private Long totalCount;

    private PageModel() {}

    public static <T> Builder<T> builder() {
        return new Builder<>();
    }

    public static class Builder<T> {
        private final PageModel<T> model = new PageModel<>();

        public Builder<T> list(T list) {
            model.setList(list);
            return this;
        }

        public Builder<T> totalCount(Long totalCount) {
            model.setTotalCount(totalCount);
            return this;
        }

        public PageModel<T> build() {
            return model;
        }
    }
}

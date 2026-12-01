package com.basil.flow.common.base.web;

import com.basil.flow.common.base.model.BaseResult;

public class BaseController {

    protected <T> BaseResult<T> success(T data) {
        return BaseResult.success(data);
    }

    protected <T> BaseResult<T> success() {
        return BaseResult.success();
    }
}

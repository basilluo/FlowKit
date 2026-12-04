package com.basil.flow.api.param;

import lombok.Data;

/**
 * 事件执行结果
 *
 * @author luole
 */
@Data
public class EventExecuteResult {

    /**
     * 是否成功
     */
    private boolean success;

    /**
     * 结果消息
     */
    private String message;

    /**
     * 返回数据
     */
    private Object data;

    public static EventExecuteResult success(String message) {
        EventExecuteResult result = new EventExecuteResult();
        result.setSuccess(true);
        result.setMessage(message);
        return result;
    }

    public static EventExecuteResult success(String message, Object data) {
        EventExecuteResult result = new EventExecuteResult();
        result.setSuccess(true);
        result.setMessage(message);
        result.setData(data);
        return result;
    }

    public static EventExecuteResult fail(String message) {
        EventExecuteResult result = new EventExecuteResult();
        result.setSuccess(false);
        result.setMessage(message);
        return result;
    }
}

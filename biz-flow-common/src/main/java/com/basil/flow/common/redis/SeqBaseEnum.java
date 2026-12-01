package com.basil.flow.common.redis;

public interface SeqBaseEnum {
    String getPrefix();
    String getBusinessModule();
    Integer getLength();
    default String getImpl() {
        return null;
    }
}

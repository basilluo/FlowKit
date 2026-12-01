package com.basil.flow.common.redis;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

@Component
public class SequenceGenerator {

    private static final String SEQ_KEY_PREFIX = "flowkit:seq:";

    @Resource
    private StringRedisTemplate stringRedisTemplate;

    public String getIncreaseSeq(SeqBaseEnum seqEnum) {
        String key = SEQ_KEY_PREFIX + seqEnum.getBusinessModule();
        Long seq = stringRedisTemplate.opsForValue().increment(key);
        stringRedisTemplate.expire(key, 1, TimeUnit.DAYS);
        return formatSeq(seqEnum.getPrefix(), seq, seqEnum.getLength());
    }

    public List<String> getBatchIncreaseSeq(SeqBaseEnum seqEnum, int count) {
        String key = SEQ_KEY_PREFIX + seqEnum.getBusinessModule();
        Long startSeq = stringRedisTemplate.opsForValue().increment(key, count);
        stringRedisTemplate.expire(key, 1, TimeUnit.DAYS);
        List<String> result = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            result.add(formatSeq(seqEnum.getPrefix(), startSeq - count + i + 1, seqEnum.getLength()));
        }
        return result;
    }

    private String formatSeq(String prefix, Long seq, Integer length) {
        int prefixLen = prefix != null ? prefix.length() : 0;
        int numLen = (length != null ? length : 20) - prefixLen;
        String numStr = String.valueOf(seq);
        if (numStr.length() < numLen) {
            StringBuilder sb = new StringBuilder(prefix != null ? prefix : "");
            for (int i = 0; i < numLen - numStr.length(); i++) {
                sb.append('0');
            }
            sb.append(numStr);
            return sb.toString();
        }
        return (prefix != null ? prefix : "") + numStr;
    }
}

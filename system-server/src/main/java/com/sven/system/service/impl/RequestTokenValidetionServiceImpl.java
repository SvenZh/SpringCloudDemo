package com.sven.system.service.impl;

import java.time.Duration;
import java.util.UUID;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import com.sven.common.domain.message.ResponseMessage;
import com.sven.common.dubbo.server.IRequestTokenValidetionService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service("dubboRequestTokenValidetionService")
@Slf4j
@RequiredArgsConstructor
public class RequestTokenValidetionServiceImpl implements IRequestTokenValidetionService {
    private static final String TOKEN_KEY_PREFIX = "request:token:";
    private final RedisTemplate<String, String> redisTemplate;

    @Override
    public ResponseMessage<Boolean> validetion(String requestToken) {
        if (StringUtils.isBlank(requestToken)) {
            return ResponseMessage.ok(false);
        }
        
        boolean resposne = redisTemplate.delete(TOKEN_KEY_PREFIX + requestToken);

        return ResponseMessage.ok(resposne);
    }

    @Override
    public ResponseMessage<String> generation() {
        String requestToken = UUID.randomUUID().toString();
        redisTemplate.opsForValue().set(TOKEN_KEY_PREFIX + requestToken, "requestToken", Duration.ofSeconds(30));

        return ResponseMessage.ok(requestToken);
    }
}

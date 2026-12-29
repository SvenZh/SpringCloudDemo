package com.sven.common.dubbo.server;

import com.sven.common.domain.message.ResponseMessage;

public interface IRequestTokenValidetionService {

    public ResponseMessage<String> generation(final Long userId);

    public ResponseMessage<Boolean> validetion(final String requestToken, final Long userId);
}

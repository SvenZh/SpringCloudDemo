package com.sven.common.dubbo.server;

import com.sven.common.domain.message.ResponseMessage;

public interface IRequestTokenValidetionService {

    public ResponseMessage<String> generation();

    public ResponseMessage<Boolean> validetion(final String requestToken);
}

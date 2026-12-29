package com.sven.system.controller;

import java.math.BigDecimal;

import org.apache.dubbo.config.RegistryConfig;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.sven.common.annotation.RequestTokenAnnotation;
import com.sven.common.domain.message.IBaseResponseMessage;
import com.sven.common.domain.message.ResponseMessage;
import com.sven.common.dubbo.server.IRequestTokenValidetionService;
import com.sven.common.dubbo.server.IUserService;
import com.sven.common.security.NoToken;
import com.sven.common.utils.DubboUtils;
import com.sven.common.vo.UserVO;

@RestController
@RequestMapping("/dubbo-test")
public class DubboTestController {

    @NoToken
    @GetMapping("/proxy")
    @RequestTokenAnnotation
    public IBaseResponseMessage<UserVO> testDubboProxy(@RequestParam("group") String group) {
        IUserService userService = DubboUtils.getDubboProxy(IUserService.class, group, "1.0.0", 50000,
                "dubboMdcFilter,consumerFilter,providerFilter");

        ResponseMessage<UserVO> response = userService.retrieveUserInfoByName("Sven");
        return response;
    }

    @NoToken
    @GetMapping("/getToken")
    public IBaseResponseMessage<String> getToken(@RequestParam("group") String group) {
        IRequestTokenValidetionService requestTokenValidetionService = DubboUtils.getDubboProxy(
                IRequestTokenValidetionService.class,
                group,
                "1.0.0",
                50000,
                "dubboMdcFilter,consumerFilter,providerFilter");

        ResponseMessage<String> response = requestTokenValidetionService.generation();
        return response;
    }

}

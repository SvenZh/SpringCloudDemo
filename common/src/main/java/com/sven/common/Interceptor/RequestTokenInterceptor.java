package com.sven.common.Interceptor;

import java.io.PrintWriter;

import org.apache.commons.lang3.StringUtils;
import org.springframework.http.HttpStatus;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.ModelAndView;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sven.common.annotation.RequestTokenAnnotation;
import com.sven.common.constant.UserContextHolder;
import com.sven.common.domain.message.ErrorDetails;
import com.sven.common.domain.message.ResponseMessage;
import com.sven.common.dubbo.server.IRequestTokenValidetionService;
import com.sven.common.exception.BusinessExceptionEnum;
import com.sven.common.security.UserInfo;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public class RequestTokenInterceptor implements HandlerInterceptor {

    private IRequestTokenValidetionService requestTokenValidetionService;
    
    private ObjectMapper objectMapper;

    public RequestTokenInterceptor(IRequestTokenValidetionService requestTokenValidetionService,
            ObjectMapper objectMapper) {
        this.requestTokenValidetionService = requestTokenValidetionService;
        this.objectMapper = objectMapper;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex)
            throws Exception {
    }

    @Override
    public void postHandle(HttpServletRequest request, HttpServletResponse response, Object handler,
            ModelAndView modelAndView) throws Exception {
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws Exception {

        if (handler instanceof HandlerMethod handlerMethod) {
            RequestTokenAnnotation requestTokenAnnotation = handlerMethod.getMethodAnnotation(RequestTokenAnnotation.class);
            if (requestTokenAnnotation != null) {
                String name = requestTokenAnnotation.name();
                String requestToken = request.getHeader(name);
                UserInfo userinfo = UserContextHolder.getUser();
                if (StringUtils.isBlank(requestToken) || !requestTokenValidetionService.validetion(requestToken, userinfo.getId()).getData()) {
                    response.setCharacterEncoding("UTF-8");
                    response.setContentType("application/json; charset=utf-8");
                    response.setStatus(HttpStatus.BAD_REQUEST.value());

                    ResponseMessage<String> result = new ResponseMessage<>();
                    result.setError(new ErrorDetails(BusinessExceptionEnum.reqeust_token_valid_exception));
                    PrintWriter printWriter = response.getWriter();
                    printWriter.append(objectMapper.writeValueAsString(result));

                    return false;
                }
            }
        }

        return true;
    }

}

package com.sven.common.dubbo.filter;

import java.net.InetSocketAddress;
import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

import org.apache.dubbo.common.extension.Activate;
import org.apache.dubbo.common.utils.NetUtils;
import org.apache.dubbo.rpc.Filter;
import org.apache.dubbo.rpc.Invocation;
import org.apache.dubbo.rpc.Invoker;
import org.apache.dubbo.rpc.Result;
import org.apache.dubbo.rpc.RpcContext;
import org.apache.dubbo.rpc.RpcException;
import org.springframework.util.StopWatch;

import com.alibaba.fastjson2.JSON;
import com.sven.common.domain.message.ResponseMessage;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Activate(group = { "consumer", "provider" })
public class DubboLogFilter implements Filter {

    @Override
    public Result invoke(Invoker<?> invoker, Invocation invocation) throws RpcException {
        System.out.println("=== DubboLog Filter 开始 ===");
        StopWatch stopWatch = new StopWatch();
        stopWatch.start();
        Result result = invoker.invoke(invocation);
        stopWatch.stop();
        recordResult(invoker, invocation, result, stopWatch.getTotalTimeMillis());
        System.out.println("=== DubboLog Filter 开始 ===");
        return result;
    }

    private void recordResult(Invoker<?> invoker, Invocation invocation, Result result, long duration) {
        String className = invoker.getInterface().getSimpleName();
        String methodName = invocation.getMethodName();
        String remoteIp = getRemoteIp();
        String req = JSON.toJSONString(invocation.getArguments());
        String res = "";
        boolean isProvider = RpcContext.getServiceContext().isProviderSide();
        if (result.hasException()) {
            Throwable ex = result.getException();
            res = ex.getClass().getSimpleName() + ":" + ex.getMessage();
        } else {
            ResponseMessage<?> resposneValue = (ResponseMessage<?>) result.getValue();
            if(resposneValue.getData() instanceof Collection data){
                Collection<?> list = (Collection<?>) data;

                if (list.size() > 10) {
                    List<Object> finalResponse = list.stream().limit(10).collect(Collectors.toList());
                    resposneValue = ResponseMessage.ok(finalResponse);
                }
            }

            res = JSON.toJSONString(resposneValue);
            if (res.length() > 1024) {
                res = res.substring(0, 1024);
            }
        }

        String header = isProvider ? "Result" : "Invoke";
        String side = isProvider ? "Consumer" : "Provider";
        log.info("{}:{}:{}|req:{}|res:{}|duration:{}ms|{}:{}", header, className, methodName,
                req, res, duration, side, remoteIp);
    }

    private String getRemoteIp() {
        InetSocketAddress address = RpcContext.getServiceContext().getRemoteAddress();
        if (address == null) {
            return "";
        }
        String host;
        if (address.getAddress() == null) {
            host = address.getHostName();
        } else {
            host = address.getAddress().getHostAddress();
        }
        return NetUtils.filterLocalHost(host) + ":" + address.getPort();
    }
}

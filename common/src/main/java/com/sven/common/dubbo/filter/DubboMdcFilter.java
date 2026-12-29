package com.sven.common.dubbo.filter;

import org.apache.dubbo.common.extension.Activate;
import org.apache.dubbo.rpc.Filter;
import org.apache.dubbo.rpc.Invocation;
import org.apache.dubbo.rpc.Invoker;
import org.apache.dubbo.rpc.Result;
import org.apache.dubbo.rpc.RpcContext;
import org.apache.dubbo.rpc.RpcException;
import org.slf4j.MDC;

import com.sven.common.constant.AppConstant;

@Activate(group = { "consumer", "provider" })
public class DubboMdcFilter implements Filter {

    @Override
    public Result invoke(Invoker<?> invoker, Invocation invocation) throws RpcException {
        System.out.println("=== DubboMdc Filter 开始 ===");
        RpcContext context = RpcContext.getServiceContext();

        if (context.isConsumerSide()) {
            // 消费端：MDC -> Attachment
            String traceId = MDC.get(AppConstant.TRACE_ID);
            if (traceId != null) {
                context.setAttachment(AppConstant.TRACE_ID, traceId);
            }
        }

        if (context.isProviderSide()) {
            // 提供端：Attachment -> MDC
            String traceId = context.getAttachment(AppConstant.TRACE_ID);
            if (traceId != null) {
                MDC.put(AppConstant.TRACE_ID, traceId);
            }
        }

        try {
            System.out.println("=== DubboMdc Filter 结束 ===");
            return invoker.invoke(invocation);
        } finally {
            // 提供端必须在 finally 中清理，防止线程池复用导致上下文串扰
            if (context.isProviderSide()) {
                MDC.remove(AppConstant.TRACE_ID);
            }
        }
    }

}

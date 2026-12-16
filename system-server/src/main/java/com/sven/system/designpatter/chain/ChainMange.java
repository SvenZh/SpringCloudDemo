package com.sven.system.designpatter.chain;

import java.util.ArrayList;
import java.util.List;

public class ChainMange {

    private final List<RequestValidtion> requestValidtion = new ArrayList<>();

    public ChainMange add(RequestValidtion validator) {
        requestValidtion.add(validator);
        return this;
    }

    /**
     * 执行所有校验器（按顺序，任一失败即中断）
     */
    public boolean validate(Order order) {
        if (requestValidtion.isEmpty()) {
            return true;
        }
        // 动态链接
        for (int i = 0; i < requestValidtion.size() - 1; i++) {
            requestValidtion.get(i).setNext(requestValidtion.get(i + 1));
        }
        return requestValidtion.get(0).validate(order);
    }

}

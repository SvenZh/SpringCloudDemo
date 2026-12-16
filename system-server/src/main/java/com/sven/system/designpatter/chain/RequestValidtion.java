package com.sven.system.designpatter.chain;

public abstract class RequestValidtion {

    protected RequestValidtion next;

    public RequestValidtion setNext(RequestValidtion next) {
        this.next = next;
        return next;
    }

    /**
     * 模板方法：先执行自身校验，通过后传递给下一个
     */
    public final boolean validate(Order order) {
        boolean result = doValidate(order);
        if (!result) {
            return false;
        }
        if (next != null) {
            return next.validate(order);
        }
        return true;
    }

    protected abstract boolean doValidate(Order order);
}

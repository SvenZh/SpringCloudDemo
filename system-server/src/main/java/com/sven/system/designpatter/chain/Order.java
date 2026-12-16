package com.sven.system.designpatter.chain;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class Order {
    private String orderId;
    private String userId;
    private String productId;
}

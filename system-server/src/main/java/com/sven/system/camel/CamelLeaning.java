package com.sven.system.camel;

import org.apache.camel.builder.RouteBuilder;
import org.springframework.stereotype.Component;

@Component
public class CamelLeaning extends RouteBuilder {

    @Override
    public void configure() throws Exception {
        from("direct:start")
                .transform().xquery("/people/person", String.class)
                .log("---------读取到的内容: ${body}");
    }
}
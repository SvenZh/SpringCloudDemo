package com.sven.system.conf;

import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.sven.common.filter.MdcFilter;
import com.sven.common.filter.RepeatableReadHttpServletRequestFilter;

@Configuration
public class FilterConfig {

    @Bean
    public FilterRegistrationBean<MdcFilter> mdcFilter() {
        FilterRegistrationBean<MdcFilter> registration = new FilterRegistrationBean<>();
        registration.setFilter(new MdcFilter());
        registration.setName("mdcFilter");
        registration.addUrlPatterns("/*");
        
        return registration;
    }

    @Bean
    public FilterRegistrationBean<RepeatableReadHttpServletRequestFilter> repeatableReadHttpServletRequestFilter() {
        FilterRegistrationBean<RepeatableReadHttpServletRequestFilter> registration = new FilterRegistrationBean<>();
        registration.setFilter(new RepeatableReadHttpServletRequestFilter());
        registration.setName("repeatableReadHttpServletRequestFilter");
        registration.addUrlPatterns("/*");

        return registration;
    }
}

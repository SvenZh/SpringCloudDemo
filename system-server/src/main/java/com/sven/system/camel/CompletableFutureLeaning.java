package com.sven.system.camel;

import java.util.Collections;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

import org.springframework.util.StopWatch;

import com.alibaba.nacos.shaded.com.google.common.collect.Lists;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public class CompletableFutureLeaning {
    public static void main(String[] args) {
        List<Integer> ids = Lists.newArrayList(1, 2, 3, 4, 5, 6, 7, 8, 9);
        completableFutrue(ids);
        test(ids);
    }

    private static List<String> getData(Integer id) {
        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
        }

        return Lists.newArrayList("data-" + id);
    }

    private static void test(List<Integer> ids) {
        StopWatch watch = new StopWatch();
        watch.start();
        List<String> response = ids.stream().map(id -> getData(id)).flatMap(List::stream).collect(Collectors.toList());
        watch.stop();
        System.out.println(response);
        System.out.println(watch.getTotalTimeSeconds());
    }

    private static void completableFutrue(List<Integer> ids){
        StopWatch watch = new StopWatch();
        watch.start();
        List<CompletableFuture<List<String>>> completableFuture = ids.stream()
                .map(id -> CompletableFuture.supplyAsync(() -> getData(id)).exceptionally(ex -> {
                    log.info(ex.getMessage());
                    return Collections.emptyList();
                }))
                .collect(Collectors.toList());

        CompletableFuture.allOf(completableFuture.toArray(new CompletableFuture[0])).join();
        List<String> response = completableFuture.stream().map(CompletableFuture::join).flatMap(List::stream).collect(Collectors.toList());
        watch.stop();
        System.out.println(response);
        System.out.println(watch.getTotalTimeSeconds());
    }

}

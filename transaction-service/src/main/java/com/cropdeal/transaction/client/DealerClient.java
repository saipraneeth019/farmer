package com.cropdeal.transaction.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.Map;

@FeignClient(name = "dealer-service")
public interface DealerClient {

    @GetMapping("/api/dealers/{id}")
    Map<String, Object> getDealer(@PathVariable("id") Long id);
}

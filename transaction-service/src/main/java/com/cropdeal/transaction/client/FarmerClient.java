package com.cropdeal.transaction.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.Map;

@FeignClient(name = "farmer-service")
public interface FarmerClient {

    @GetMapping("/api/farmers/{id}")
    Map<String, Object> getFarmer(@PathVariable("id") Long id);
}

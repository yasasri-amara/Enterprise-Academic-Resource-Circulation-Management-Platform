package com.bibliotech.rental.client;

import com.bibliotech.rental.dto.FineRecordRequest;
import com.bibliotech.rental.dto.FineResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "fine-service")
public interface FineServiceClient {

    @PostMapping("/fines/record")
    FineResponse record(@RequestBody FineRecordRequest request);
}
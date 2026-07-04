package com.commerceflow.orderservice.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import com.commerceflow.orderservice.model.ProductResponse;

@FeignClient(name="product-service")
public interface ProductClient {

	 @GetMapping("/api/products/{id}")
	    ProductResponse getProductById(@PathVariable Long id);
	
}

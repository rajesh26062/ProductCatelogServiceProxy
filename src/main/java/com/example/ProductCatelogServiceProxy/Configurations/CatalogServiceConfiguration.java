package com.example.ProductCatelogServiceProxy.Configurations;

import com.example.ProductCatelogServiceProxy.Clients.FakeStore.Client.FakeStoreApiClient;
import com.example.ProductCatelogServiceProxy.Repositories.ProductRepo;
import com.example.ProductCatelogServiceProxy.Srevices.FakeStoreProductService;
import com.example.ProductCatelogServiceProxy.Srevices.StorageProductService;
import com.example.ProductCatelogServiceProxy.Srevices.iProductService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.client.JdkClientHttpRequestFactory;

import java.net.http.HttpClient;
import java.time.Duration;

@Configuration
public class CatalogServiceConfiguration {

    @Bean
    RestTemplate fakeStoreRestTemplate(
            RestTemplateBuilder builder,
            @Value("${fakestore.connect-timeout-ms}") long connectTimeoutMs,
            @Value("${fakestore.read-timeout-ms}") long readTimeoutMs) {
        JdkClientHttpRequestFactory requestFactory = new JdkClientHttpRequestFactory(
                HttpClient.newBuilder().connectTimeout(Duration.ofMillis(connectTimeoutMs)).build());
        requestFactory.setReadTimeout(Duration.ofMillis(readTimeoutMs));
        return builder.requestFactory(() -> requestFactory).build();
    }

    @Bean
    FakeStoreApiClient fakeStoreApiClient(
            RestTemplate fakeStoreRestTemplate,
            @Value("${fakestore.base-url}") String baseUrl) {
        return new FakeStoreApiClient(fakeStoreRestTemplate, baseUrl);
    }

    @Bean
    iProductService productService(
            @Value("${catalog.service.mode:storage}") String mode,
            ProductRepo productRepo,
            FakeStoreApiClient fakeStoreApiClient) {
        return switch (mode.toLowerCase()) {
            case "storage" -> new StorageProductService(productRepo);
            case "fakestore" -> new FakeStoreProductService(fakeStoreApiClient);
            default -> throw new IllegalStateException("Unsupported CATALOG_SERVICE_MODE: " + mode);
        };
    }
}

package com.example.ProductCatelogServiceProxy.Clients.FakeStore.Client;

import com.example.ProductCatelogServiceProxy.Clients.FakeStore.Dtos.FakeStoreProductDto;
import com.example.ProductCatelogServiceProxy.Exceptions.UpstreamServiceException;
import org.springframework.http.HttpMethod;
import org.springframework.http.RequestEntity;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.net.URI;
import java.util.Arrays;
import java.util.List;

public class FakeStoreApiClient {
    private final RestTemplate restTemplate;
    private final String baseUrl;

    public FakeStoreApiClient(RestTemplate restTemplate, String baseUrl) {
        this.restTemplate = restTemplate;
        this.baseUrl = baseUrl.replaceAll("/$", "");
    }

    public List<FakeStoreProductDto> getAllProducts() {
        try {
            FakeStoreProductDto[] response = restTemplate.getForObject(
                    baseUrl + "/products", FakeStoreProductDto[].class);
            if (response == null) {
                throw new UpstreamServiceException("FakeStore returned an empty product list response", null);
            }
            return Arrays.asList(response);
        } catch (RestClientException exception) {
            throw new UpstreamServiceException("FakeStore product list request failed", exception);
        }
    }

    public FakeStoreProductDto getProductById(Long productId) {
        return exchange(HttpMethod.GET, "/products/" + productId, null);
    }

    public FakeStoreProductDto addProduct(FakeStoreProductDto product) {
        return exchange(HttpMethod.POST, "/products", product);
    }

    public FakeStoreProductDto updateProduct(Long productId, FakeStoreProductDto product) {
        return exchange(HttpMethod.PATCH, "/products/" + productId, product);
    }

    private FakeStoreProductDto exchange(HttpMethod method, String path, FakeStoreProductDto body) {
        try {
            RequestEntity<FakeStoreProductDto> request =
                    new RequestEntity<>(body, method, URI.create(baseUrl + path));
            ResponseEntity<FakeStoreProductDto> response =
                    restTemplate.exchange(request, FakeStoreProductDto.class);
            if (!response.getStatusCode().is2xxSuccessful() || response.getBody() == null) {
                throw new UpstreamServiceException("FakeStore returned an invalid product response", null);
            }
            return response.getBody();
        } catch (RestClientException | IllegalArgumentException exception) {
            throw new UpstreamServiceException("FakeStore product request failed", exception);
        }
    }
}

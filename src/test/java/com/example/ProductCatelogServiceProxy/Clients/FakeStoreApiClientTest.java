package com.example.ProductCatelogServiceProxy.Clients;

import com.example.ProductCatelogServiceProxy.Clients.FakeStore.Client.FakeStoreApiClient;
import org.junit.jupiter.api.Test;
import org.springframework.web.client.RestTemplate;
import org.springframework.test.web.client.MockRestServiceServer;

import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.junit.jupiter.api.Assertions.assertEquals;

class FakeStoreApiClientTest {
    @Test
    void mapsExternalImageAndRatingFields() {
        RestTemplate restTemplate = new RestTemplate();
        MockRestServiceServer server = MockRestServiceServer.bindTo(restTemplate).build();
        server.expect(requestTo("http://fake.test/products/1"))
                .andRespond(withSuccess("""
                        {"id":1,"title":"Demo","description":"Synthetic","price":10.5,"image":"https://example.test/image.png","category":"demo","rating":{"rate":4.5,"count":10}}
                        """, APPLICATION_JSON));

        var result = new FakeStoreApiClient(restTemplate, "http://fake.test").getProductById(1L);

        assertEquals("https://example.test/image.png", result.getImageUrl());
        assertEquals(4.5, result.getRating().getRate());
        server.verify();
    }
}

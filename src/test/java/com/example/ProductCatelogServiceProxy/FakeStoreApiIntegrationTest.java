package com.example.ProductCatelogServiceProxy;

import com.example.ProductCatelogServiceProxy.Srevices.FakeStoreProductService;
import com.example.ProductCatelogServiceProxy.Srevices.iProductService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestTemplate;

import java.net.SocketTimeoutException;

import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.springframework.http.HttpMethod.*;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.response.MockRestResponseCreators.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {
        "catalog.service.mode=fakestore",
        "fakestore.base-url=http://fake.test",
        "spring.datasource.url=jdbc:h2:mem:fake-api;DB_CLOSE_DELAY=-1",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
@AutoConfigureMockMvc
class FakeStoreApiIntegrationTest {
    @Autowired MockMvc mvc;
    @Autowired RestTemplate restTemplate;
    @Autowired iProductService service;
    MockRestServiceServer server;

    @BeforeEach
    void setup() {
        assertInstanceOf(FakeStoreProductService.class, service);
        server = MockRestServiceServer.bindTo(restTemplate).build();
    }

    @Test
    void listAndDetailMapExternalFields() throws Exception {
        String product = """
                {"id":7,"title":"Mock","description":"Fixture","price":3.5,"image":"https://example.test/a.png","category":"demo","rating":{"rate":4.5,"count":9}}
                """;
        server.expect(requestTo("http://fake.test/products"))
                .andRespond(withSuccess("[" + product + "]", MediaType.APPLICATION_JSON));
        mvc.perform(get("/products")).andExpect(status().isOk())
                .andExpect(jsonPath("$[0].imageUrl").value("https://example.test/a.png"))
                .andExpect(jsonPath("$[0].rating.count").value(9));
        server.verify();
        server.reset();
        server.expect(requestTo("http://fake.test/products/7"))
                .andRespond(withSuccess(product, MediaType.APPLICATION_JSON));
        mvc.perform(get("/products/7")).andExpect(status().isOk())
                .andExpect(jsonPath("$.rating.rate").value(4.5));
        server.verify();
    }

    @Test
    void simulatedCreateAndSparsePatchUseExpectedMethods() throws Exception {
        String response = """
                {"id":8,"title":"Mock","description":"Fixture","price":3.5,"image":"https://example.test/a.png","category":"demo"}
                """;
        server.expect(requestTo("http://fake.test/products")).andExpect(method(POST))
                .andRespond(withSuccess(response, MediaType.APPLICATION_JSON));
        mvc.perform(post("/products").contentType(MediaType.APPLICATION_JSON).content("""
                {"title":"Mock","description":"Fixture","price":3.5,"imageUrl":"https://example.test/a.png","category":"demo"}
                """)).andExpect(status().isCreated()).andExpect(jsonPath("$.id").value(8));
        server.verify();
        server.reset();
        server.expect(requestTo("http://fake.test/products/8")).andExpect(method(PATCH))
                .andExpect(org.springframework.test.web.client.match.MockRestRequestMatchers.content().json("{\"price\":4.0}", true))
                .andRespond(withSuccess(response.replace("3.5", "4.0"), MediaType.APPLICATION_JSON));
        mvc.perform(patch("/products/8").contentType(MediaType.APPLICATION_JSON)
                .content("{\"price\":4.0}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.price").value(4.0));
        server.verify();
    }

    @Test
    void upstreamErrorsAndMalformedBodyBecomeBadGateway() throws Exception {
        server.expect(requestTo("http://fake.test/products/7")).andRespond(withServerError());
        mvc.perform(get("/products/7")).andExpect(status().isBadGateway())
                .andExpect(jsonPath("$.message").value("Catalog provider is currently unavailable"));
        server.verify();
        server.reset();
        server.expect(requestTo("http://fake.test/products/7")).andRespond(withBadRequest());
        mvc.perform(get("/products/7")).andExpect(status().isBadGateway());
        server.verify();
        server.reset();
        server.expect(requestTo("http://fake.test/products/7"))
                .andRespond(withSuccess("{bad json", MediaType.APPLICATION_JSON));
        mvc.perform(get("/products/7")).andExpect(status().isBadGateway());
        server.verify();
    }

    @Test
    void emptyBodyAndTimeoutBecomeBadGateway() throws Exception {
        server.expect(requestTo("http://fake.test/products/7"))
                .andRespond(withSuccess("", MediaType.APPLICATION_JSON));
        mvc.perform(get("/products/7")).andExpect(status().isBadGateway());
        server.verify();
        server.reset();
        server.expect(requestTo("http://fake.test/products/7"))
                .andRespond(request -> { throw new ResourceAccessException("simulated timeout", new SocketTimeoutException()); });
        mvc.perform(get("/products/7")).andExpect(status().isBadGateway());
        server.verify();
    }
}

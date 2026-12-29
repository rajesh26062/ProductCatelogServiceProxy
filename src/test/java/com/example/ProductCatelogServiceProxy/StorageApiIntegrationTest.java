package com.example.ProductCatelogServiceProxy;

import com.example.ProductCatelogServiceProxy.Srevices.StorageProductService;
import com.example.ProductCatelogServiceProxy.Srevices.iProductService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {
        "catalog.service.mode=storage",
        "spring.datasource.url=jdbc:h2:mem:storage-api;DB_CLOSE_DELAY=-1",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
@AutoConfigureMockMvc
class StorageApiIntegrationTest {
    @Autowired MockMvc mvc;
    @Autowired iProductService service;

    @Test
    void createReadPatchAndListPersistThroughHttp() throws Exception {
        assertInstanceOf(StorageProductService.class, service);
        String body = """
                {"title":"Synthetic","description":"Demo only","price":12.5,"imageUrl":"https://example.test/a.png","category":"demo"}
                """;
        String response = mvc.perform(post("/products").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").value("Synthetic"))
                .andReturn().getResponse().getContentAsString();
        long id = new com.fasterxml.jackson.databind.ObjectMapper().readTree(response).get("id").asLong();
        mvc.perform(get("/products/{id}", id)).andExpect(status().isOk())
                .andExpect(jsonPath("$.category").value("demo"));
        mvc.perform(patch("/products/{id}", id).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"price\":0}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.price").value(0));
        mvc.perform(get("/products/{id}", id)).andExpect(status().isOk())
                .andExpect(jsonPath("$.price").value(0))
                .andExpect(jsonPath("$.title").value("Synthetic"));
        mvc.perform(get("/products")).andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(id));
    }

    @Test
    void missingAndInvalidRequestsHaveSafeStatuses() throws Exception {
        mvc.perform(get("/products/999999")).andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
        mvc.perform(get("/products/0")).andExpect(status().isBadRequest());
        mvc.perform(post("/products").contentType(MediaType.APPLICATION_JSON)
                .content("{\"title\":\"x\",\"description\":\"y\",\"price\":-1,\"imageUrl\":\"z\",\"category\":\"a\"}"))
                .andExpect(status().isBadRequest());
        mvc.perform(patch("/products/1").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void rejectsBlankPatchAndMalformedImageUrl() throws Exception {
        mvc.perform(patch("/products/1").contentType(MediaType.APPLICATION_JSON)
                .content("{\"title\":\"   \"}"))
                .andExpect(status().isBadRequest());
        mvc.perform(post("/products").contentType(MediaType.APPLICATION_JSON)
                .content("{\"title\":\"x\",\"description\":\"y\",\"price\":1,\"imageUrl\":\"not-a-url\",\"category\":\"a\"}"))
                .andExpect(status().isBadRequest());
    }
}

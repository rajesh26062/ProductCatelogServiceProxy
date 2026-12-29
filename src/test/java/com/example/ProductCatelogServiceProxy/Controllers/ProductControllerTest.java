package com.example.ProductCatelogServiceProxy.Controllers;

import com.example.ProductCatelogServiceProxy.DTO.ProductCreateRequest;
import com.example.ProductCatelogServiceProxy.DTO.ProductResponse;
import com.example.ProductCatelogServiceProxy.Models.Product;
import com.example.ProductCatelogServiceProxy.Srevices.iProductService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ProductController.class)
class ProductControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private iProductService productService;

    @Test
    void getAllProductsReturnsProductList() throws Exception {
        when(productService.getAllProducts()).thenReturn(List.of(product(1L)));

        mockMvc.perform(get("/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1));
    }

    @Test
    void createProductReturnsCreatedAndMappedResponse() throws Exception {
        when(productService.addProduct(any(ProductCreateRequest.class))).thenReturn(product(2L));

        mockMvc.perform(post("/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title":"Demo","description":"Synthetic","price":10.5,"imageUrl":"https://example.test/image.png","category":"demo"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(2));
    }

    @Test
    void createProductRejectsMissingRequiredFields() throws Exception {
        mockMvc.perform(post("/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void rejectsNonPositiveProductId() throws Exception {
        mockMvc.perform(get("/products/0"))
                .andExpect(status().isBadRequest());
    }

    private Product product(Long id) {
        Product product = new Product();
        product.setId(id);
        product.setTitle("Demo");
        product.setPrice(10.5);
        return product;
    }
}

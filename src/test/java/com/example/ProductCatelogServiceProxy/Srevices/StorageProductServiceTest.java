package com.example.ProductCatelogServiceProxy.Srevices;

import com.example.ProductCatelogServiceProxy.DTO.ProductCreateRequest;
import com.example.ProductCatelogServiceProxy.Exceptions.ProductNotFoundException;
import com.example.ProductCatelogServiceProxy.Models.Product;
import com.example.ProductCatelogServiceProxy.Repositories.ProductRepo;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class StorageProductServiceTest {
    @Mock
    private ProductRepo productRepo;

    @InjectMocks
    private StorageProductService service;

    @Test
    void addProductPersistsMappedEntity() {
        Product saved = new Product();
        saved.setId(1L);
        when(productRepo.save(any(Product.class))).thenReturn(saved);

        Product result = service.addProduct(new ProductCreateRequest(
                "Demo", "Synthetic", 10.0, "https://example.test/image.png", "demo"));

        assertEquals(1L, result.getId());
    }

    @Test
    void missingProductRaisesNotFound() {
        when(productRepo.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ProductNotFoundException.class, () -> service.getProductById(99L));
    }
}

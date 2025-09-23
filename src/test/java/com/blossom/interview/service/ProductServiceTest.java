package com.blossom.interview.service;

import com.blossom.interview.dto.ProductSalesDTO;
import com.blossom.interview.model.product.Product;
import com.blossom.interview.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private ProductService productService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void createProduct_shouldSaveAndReturnProduct() {
        Product toSave = new Product(null, "Test Product", "Description", 100.0, "Category");
        Product saved = new Product(1L, "Test Product", "Description", 100.0, "Category");

        when(productRepository.save(any(Product.class))).thenReturn(saved);

        Product result = productService.create(toSave);

        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getName()).isEqualTo("Test Product");
        verify(productRepository, times(1)).save(toSave);
    }

    @Test
    void getById_shouldReturnProductIfExists() {
        Product product = new Product(1L, "Test Product", "Description", 100.0, "Category");
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));

        Product result = productService.getById(1L).orElse(null);

        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getName()).isEqualTo("Test Product");
    }

    @Test
    void getById_shouldThrowIfNotFound() {
        when(productRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> productService.getById(1L));
    }

    @Test
    void updateProduct_shouldModifyAndReturnUpdatedProduct() {
        Product existing = new Product(1L, "Old Product", "Description", 50.0, "Category");
        Product updated = new Product(1L, "New Product", "Description", 150.0, "Category");

        when(productRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(productRepository.save(any(Product.class))).thenReturn(updated);

        existing.setName("New Product");
        existing.setPrice(150.0);

        Product result = productService.update(existing);

        assertThat(result.getName()).isEqualTo("New Product");
        assertThat(result.getPrice()).isEqualTo(150.0);
    }

    @Test
    void deleteProduct_shouldRemoveProduct() {
        Product product = new Product(1L, "Test Product", "Description", 100.0, "Category");
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        verify(productRepository).deleteById(1L);

        productService.delete(1L);

        verify(productRepository, times(1)).delete(product);
    }

    @Test
    void search_shouldReturnPagedResults() {
        // given
        Product product = new Product(1L, "Test Product", "Description", 100.0, "Category");
        Page<Product> page = new PageImpl<>(Collections.singletonList(product));

        when(productRepository.searchProducts(
                anyString(), anyString(), anyDouble(), anyDouble(), any(Pageable.class)
        )).thenReturn(page);

        // when
        Page<Product> result = productService.search("Test", "Category", 50.0, 150.0, 0, 10, "name", "asc");

        // then
        assertThat(result).isNotNull();
        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0).getName()).isEqualTo("Test Product");
    }

    @Test
    void getTopSellingProducts_shouldReturnFromRepository() {
        // given
        Product product = new Product(1L, "Best Seller", "Description", 500.0, "Category");
        Object[] row = new Object[]{product, 10L};
        when(productRepository.findBestSellingProducts())
                .thenReturn(Collections.singletonList(row));

        // when
        List<ProductSalesDTO> result = productService.getBestSellingProducts();

        // then
        assertThat(result).hasSize(1);
        ProductSalesDTO dto = result.get(0);

        assertThat(dto.getProduct().getName()).isEqualTo("Best Seller");
        assertThat(dto.getSalesCount()).isEqualTo(10L);
    }


}

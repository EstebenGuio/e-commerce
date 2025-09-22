package com.blossom.interview.service;

import com.blossom.interview.dto.ProductSalesDTO;
import com.blossom.interview.model.product.Product;
import com.blossom.interview.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;

    /**
     * Creates a product
     *
     * @param product
     * @return
     */
    public Product create(Product product) {
        return productRepository.save(product);
    }

    /**
     * Get the product by id
     *
     * @param id
     * @return
     */
    public Optional<Product> getById(Long id) {
        return productRepository.findById(id);
    }

    /**
     * Update a product by id
     *
     * @param product
     * @return
     */
    public Product update(Product product) {
        return productRepository.save(product);
    }

    /**
     * Deletes a product by id
     *
     * @param id
     */
    public void delete(Long id) {
        productRepository.deleteById(id);
    }

    /**
     * Find a product
     *
     * @param name
     * @param category
     * @param minPrice
     * @param maxPrice
     * @param page
     * @param size
     * @param sortBy
     * @param direction
     * @return
     */
    public Page<Product> search(String name, String category, Double minPrice, Double maxPrice, int page, int size, String sortBy, String direction) {
        Sort sort = direction.equalsIgnoreCase("desc") ? Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);
        return productRepository.searchProducts(name, category, minPrice, maxPrice, pageable);
    }

    /**
     * Get best selling products
     *
     * @return
     */
    public List<ProductSalesDTO> getBestSellingProducts() {
        List<Object[]> results = productRepository.findBestSellingProducts();
        return results.stream()
                .map(obj -> new ProductSalesDTO(
                        ((Product) obj[0]),
                        (Long) obj[1]
                ))
                .toList();
    }

}

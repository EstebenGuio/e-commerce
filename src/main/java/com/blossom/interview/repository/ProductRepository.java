package com.blossom.interview.repository;

import com.blossom.interview.model.product.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {

    /**
     * Search products filtering by several fields
     *
     * @param name
     * @param category
     * @param minPrice
     * @param maxPrice
     * @param pageable
     * @return
     */
    @Query("SELECT p FROM Product p " +
            "WHERE (:name IS NULL OR LOWER(p.name) LIKE LOWER(CONCAT('%', :name, '%'))) " +
            "AND (:category IS NULL OR p.category = :category) " +
            "AND (:minPrice IS NULL OR p.price >= :minPrice) " +
            "AND (:maxPrice IS NULL OR p.price <= :maxPrice)")
    Page<Product> searchProducts(String name, String category, Double minPrice, Double maxPrice, Pageable pageable);

    /**
     * Find the bestsellers
     *
     * @return
     */
    @Query("SELECT p, COUNT(o) AS totalOrders " +
            "FROM Order o JOIN o.products p " +
            "GROUP BY p " +
            "ORDER BY totalOrders DESC")
    List<Object[]> findBestSellingProducts();

    Page<Product> findByNameContainingIgnoreCase(String name, Pageable pageable);

}

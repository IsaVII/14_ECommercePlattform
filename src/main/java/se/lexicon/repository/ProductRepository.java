package se.lexicon.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import se.lexicon.entity.Product;

import java.math.BigDecimal;
import java.util.List;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {

    List<Product> findByCategoryNameIgnoreCase(String categoryName);

    List<Product> findByPriceBetween(BigDecimal minPrice, BigDecimal maxPrice);

    List<Product> findByNameContainingIgnoreCase(String keyword);

    List<Product> findByPriceLessThan(BigDecimal price);

    List<Product> findByOrderByPriceAsc();

    List<Product> findByOrderByPriceDesc();

    long countByCategoryNameIgnoreCase(String categoryName);

    List<Product> findByCategoryId(Long categoryId);

    boolean existsByNameIgnoreCase(String name);
}

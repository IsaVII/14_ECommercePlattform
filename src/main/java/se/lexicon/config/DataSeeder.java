package se.lexicon.config;

import se.lexicon.entity.Category;
import se.lexicon.entity.Product;
import se.lexicon.repository.CategoryRepository;
import se.lexicon.repository.ProductRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

@Component
@Order(1)
public class DataSeeder implements CommandLineRunner {

    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;

    public DataSeeder(CategoryRepository categoryRepository, ProductRepository productRepository) {
        this.categoryRepository = categoryRepository;
        this.productRepository = productRepository;
    }

    @Override
    public void run(String... args) {
        Category electronics = seedCategory("Electronics");
        Category clothing = seedCategory("Clothing");
        Category books = seedCategory("Books");

        seedProduct("Wireless Mouse", new BigDecimal("19.99"), electronics);
        seedProduct("Mechanical Keyboard", new BigDecimal("79.99"), electronics);
        seedProduct("27-inch Monitor", new BigDecimal("249.99"), electronics);

        seedProduct("Men's T-Shirt", new BigDecimal("14.99"), clothing);
        seedProduct("Women's Jeans", new BigDecimal("39.99"), clothing);

        seedProduct("The Pragmatic Programmer", new BigDecimal("34.99"), books);
        seedProduct("Clean Code", new BigDecimal("29.99"), books);
    }

    private Category seedCategory(String name) {
        Category existing = categoryRepository.findByNameIgnoreCase(name);
        if (existing != null) {
            return existing;
        }
        return categoryRepository.save(new Category(null, name, null));
    }

    private void seedProduct(String name, BigDecimal price, Category category) {
        if (productRepository.existsByNameIgnoreCase(name)) {
            return;
        }
        Product product = new Product();
        product.setName(name);
        product.setPrice(price);
        product.setImageUrls(List.of());
        product.setCategory(category);
        productRepository.save(product);
    }
}

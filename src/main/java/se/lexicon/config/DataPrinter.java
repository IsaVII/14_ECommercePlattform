package se.lexicon.config;

import se.lexicon.entity.Category;
import se.lexicon.entity.Product;
import se.lexicon.repository.CategoryRepository;
import se.lexicon.repository.ProductRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@Order(2)
public class DataPrinter implements CommandLineRunner {

    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;

    public DataPrinter(CategoryRepository categoryRepository, ProductRepository productRepository) {
        this.categoryRepository = categoryRepository;
        this.productRepository = productRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public void run(String... args) {
        IO.println("----- Categories -----");
        for (Category category : categoryRepository.findAll()) {
            IO.println(category.getId() + ": " + category.getName());
        }

        IO.println("----- Products -----");
        for (Product product : productRepository.findAll()) {
            IO.println(product.getId() + ": " + product.getName()
                    + " | price=" + product.getPrice()
                    + " | category=" + product.getCategory().getName());
        }
    }
}

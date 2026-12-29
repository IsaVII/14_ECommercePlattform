package se.lexicon.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import se.lexicon.entity.Category;

import java.util.List;

@Repository
public interface CategoryRepository  extends JpaRepository<Category, Long> {

    Category findByNameIgnoreCase(String name);
    
    boolean existsByNameIgnoreCase(String name);

    List<Category> findByNameContainingIgnoreCase(String name);
    
    long count();
}

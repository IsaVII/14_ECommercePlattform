package se.lexicon.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

import org.springframework.stereotype.Repository;
import se.lexicon.entity.Address;

@Repository
public interface AddressRepository extends JpaRepository<Address, Long> {
    
    //Find by specific zip code
    List<Address> findByZipCode(String zipCode);
    
    // ---------- Optional -------------

    //Find by specific  city  
    List<Address> findByCity(String city);

    //Find by specific street
    List<Address> findByStreet(String street);
    
    //Count how many addresses are in a specific zip code
    long countByZipCode(String zipCode);
    
    //Find all addresses that have a zip code starting with a specific prefix
    List<Address> findByZipCodeStartingWith(String prefix);
    
    
}

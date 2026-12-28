package se.lexicon.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import se.lexicon.entity.UserProfile;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface UserProfileRepository extends JpaRepository<UserProfile, Long> {

    /*
    Required
     */

    Optional<UserProfile> findByNickname(String nickname);
    List<UserProfile> findByPhoneNumberContaining(String partialPhoneNumber);

    /*
    Optional
     */

    //Find profiles where bio is not null.
    //Find profiles by nickname starting with a prefix.


    //Find profiles created after a specific date (if applicable).
    List<UserProfile> findByCustomer_CreatedAtGreaterThan(LocalDate date);


    //Count profiles with a specific phone number prefix.

}

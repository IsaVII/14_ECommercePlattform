package se.lexicon.entity;

import jakarta.persistence.*;
import lombok.*;

@NoArgsConstructor
@AllArgsConstructor
@Setter
@Getter
@EqualsAndHashCode
@ToString

@Entity
@Table(name = "user_profiles")
public class UserProfile {
// --- Fields ---
    // --- Instance Fields ---
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String nickname;

    @Column(nullable = false, length = 100)
    private String phoneNumber;

    @Column(length = 500)
    private String bio;

    @OneToOne(mappedBy = "profile")
    private Customer customer;

/*
// --- Methods ---
    // Method 'methodName':
    static void methodName() {
        // --- Local variables ---


        // --- Body (Actions) ---


    } // Method 'methodName' end --
*/
} // Class end --
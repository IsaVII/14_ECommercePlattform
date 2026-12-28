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
@Table(name = "addresses")
public class Address {
// --- Fields ---
    // --- Instance Fields ---
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String street;

    @Column(nullable = false)
    private String city;

    @Column(nullable = false)
    private String zipCode;
/*
// --- Methods ---
    // Method 'methodName':
    static void methodName() {
        // --- Local variables ---


        // --- Body (Actions) ---


    } // Method 'methodName' end --
*/
} // Class end --
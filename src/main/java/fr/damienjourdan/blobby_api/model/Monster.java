package fr.damienjourdan.blobby_api.model;

import fr.damienjourdan.blobby_api.model.type.Gender;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;

@Entity 
@Getter 
@Table (name = "monsters")
public class Monster {
    @Id
    @GeneratedValue (strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private Integer endurance;
    private Integer minLevel;
    private Integer maxLevel;
    private String spriteKey;

    @Enumerated(EnumType.STRING)
    private Gender gender;

    private String attack;
}

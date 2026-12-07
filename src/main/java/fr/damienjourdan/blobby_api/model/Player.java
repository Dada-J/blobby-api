package fr.damienjourdan.blobby_api.model;

import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Entity 
@Getter 
@Setter 
@Table (name = "players")
public class Player {
    @Id
    @GeneratedValue (strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    private String password;

    private Integer level;

    private Integer currentLevelExperience;

    private Integer currentEndurance;

    private Integer currentMana;

    private Integer strength;

    private Integer dexterity;

    private Integer endurance;

    private Integer madness;

    private Integer availableStatPoints;

    @Embedded
    private Position position;

    @ManyToOne
    @JoinColumn(name = "world_id")
    private World world;
}

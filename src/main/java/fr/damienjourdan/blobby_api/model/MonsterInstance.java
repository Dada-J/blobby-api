package fr.damienjourdan.blobby_api.model;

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
@Table (name = "monster_instances")
public class MonsterInstance {
    @Id
    @GeneratedValue (strategy = GenerationType.IDENTITY)
    private Long id;

    @Embedded 
    private Position position;

    private Integer currentEndurance;

    private Integer level;

    @ManyToOne
    @JoinColumn(name = "world_id")
    private World world;

    @ManyToOne
    @JoinColumn(name = "monster_id")
    private Monster monster;
}

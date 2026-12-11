package fr.damienjourdan.blobby_api.model;

import java.util.HashSet;
import java.util.Set;

import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;

@Entity 
@Getter 
@Table(
    name = "teleporters",
    uniqueConstraints = {
        @UniqueConstraint(name = "uk_teleporter_world_pos", columnNames = {"world_id", "pos_x", "pos_y"})
    }
)
public class Teleporter {
    @Id 
    @GeneratedValue (strategy = GenerationType.IDENTITY)
    private Long id;

    private String spriteKey;

    @Embedded
    private Position position;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "world_source_id")
    private World worldSource;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
        name = "teleporter_world_targets",
        joinColumns = @JoinColumn(name = "teleporter_id"),
        inverseJoinColumns = @JoinColumn(name = "world_target_id")
    )
    private Set<World> WorldTargets = new HashSet<>();
}

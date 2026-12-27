package fr.damienjourdan.blobby_api.model;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

import org.hibernate.annotations.UuidGenerator;
import org.hibernate.annotations.UuidGenerator.Style;

import fr.damienjourdan.blobby_api.model.type.Gender;
import fr.damienjourdan.blobby_api.model.type.WalletType;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Entity 
@Getter 
@Setter 
@Table (name = "players")
public class Player {
    // @Id
    // @GeneratedValue (strategy = GenerationType.IDENTITY)
    // private Long id;

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @UuidGenerator(style = Style.VERSION_7)
    @Column(updatable = false, nullable = false)
    private UUID id;

    private String name;

    private String password;

    private Integer level;

    private Integer currentLevelExperience;

    private Integer currentEndurance;

    private Double currentMana = 30.0;

    private Integer strength;

    private Integer dexterity;

    private Integer endurance;

    private Integer madness;

    private Integer availableStatPoints;

    @Enumerated(EnumType.STRING)
    private WalletType walletType = WalletType.BASIC;

    @Enumerated(EnumType.STRING)
    private Gender gender;

    @Embedded
    private Position position;

    @ManyToOne
    @JoinColumn(name = "world_id")
    private World world;

    @OneToMany(mappedBy = "player", fetch = FetchType.LAZY, cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<PlayerWallet> items = new HashSet<>();
}

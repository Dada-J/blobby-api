package fr.damienjourdan.blobby_api.model;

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
@Table (name = "items")
public class Item {
    @Id 
    @GeneratedValue (strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    private String genericName;

    private Integer maxStackable;
    
    private Double spawnProbability;
    
    private String internalName;
    
    @Enumerated(EnumType.STRING)
    private WalletCategory walletCategory;

    private String spriteKey;
    // world restricted
}

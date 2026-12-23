package fr.damienjourdan.blobby_api.model;

import fr.damienjourdan.blobby_api.model.type.ItemInternalName;
import fr.damienjourdan.blobby_api.model.type.WalletCategory;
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
    
    @Enumerated(EnumType.STRING)
    private ItemInternalName internalName;
    
    @Enumerated(EnumType.STRING)
    private WalletCategory walletCategory;

    private String spriteKey;
    // world restricted
}

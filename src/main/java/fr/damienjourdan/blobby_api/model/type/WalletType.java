package fr.damienjourdan.blobby_api.model.type;

import fr.damienjourdan.blobby_api.model.WalletCategory;
import lombok.Getter;

@Getter 
public enum WalletType {
    BASIC(5, 3, 2),
    ADVANCED(10, 6, 4);

    private final int maxItems;
    private final int maxWeapons;
    private final int maxArmors;

    WalletType(int maxItems, int maxWeapons, int maxArmors) {
        this.maxItems = maxItems;
        this.maxWeapons = maxWeapons;
        this.maxArmors = maxArmors;
    }

    public int getCapacityFor(WalletCategory category) {
        if (category == null) {
            return 0;
        }

        return switch (category) {
            case ITEM -> maxItems;
            case WEAPON -> maxWeapons;
            case ARMOR -> maxArmors;
            case USELESS -> maxItems;
        };
    }
}
package fr.damienjourdan.blobby_api.dto;

import java.util.List;

import fr.damienjourdan.blobby_api.model.type.WalletCategory;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Data;

public class PlayerDto {
    @Data 
    @Builder 
    public static class PlayerSpec {
        public String name;
        public Integer level;
        public Integer currentLevelExperience;
        public Integer maxCurrentLevelExperience;
        public Integer currentEndurance;
        public Integer endurance;
        public Double currentMana;
        public Integer strength;
        public Integer dexterity;
        public Integer madness;
        public Integer availableStatPoints;
    }

    public record PlayerWallet (
        List<WalletEntryDto> items
    ) {
        public record WalletEntryDto(
            Long id,
            String name,
            WalletCategory walletCategory,
            int quantity,
            int maxStackable
        ) {}
    }

    public record StatAllocation(
            @NotNull @Min(0) Integer strengthAdded,
            @NotNull @Min(0) Integer dexterityAdded,
            @NotNull @Min(0) Integer enduranceAdded
    ) {
        public int totalPoints() {
            return strengthAdded + dexterityAdded + enduranceAdded;
        }
    }
}
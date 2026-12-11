package fr.damienjourdan.blobby_api.dto;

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
        public Integer currentMana;
        public Integer strength;
        public Integer dexterity;
        public Integer madness;
        public Integer availableStatPoints;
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
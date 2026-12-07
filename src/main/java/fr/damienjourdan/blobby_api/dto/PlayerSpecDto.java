package fr.damienjourdan.blobby_api.dto;

import lombok.Builder;
import lombok.Data;

@Data 
@Builder 
public class PlayerSpecDto {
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
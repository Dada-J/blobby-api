package fr.damienjourdan.blobby_api.dto;

import fr.damienjourdan.blobby_api.model.Position;
import lombok.Builder;
import lombok.Data;

@Data 
@Builder 
public class WorldMonsterDto {
    public String name;
    public Integer currentEndurance;
    public Position position;
    public Integer level;
}

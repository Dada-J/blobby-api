package fr.damienjourdan.blobby_api.dto;

import fr.damienjourdan.blobby_api.model.Position;
import lombok.Builder;
import lombok.Data;

@Data 
@Builder 
public class MonsterDto {
    public String name;
    public Integer currentHp;
    public Position position;
}

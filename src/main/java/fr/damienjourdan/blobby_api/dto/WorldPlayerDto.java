package fr.damienjourdan.blobby_api.dto;

import fr.damienjourdan.blobby_api.model.Position;
import lombok.Builder;
import lombok.Data;

@Data 
@Builder 
public class WorldPlayerDto {
    public Long id;
    public String name;
    public Position position;
    public Boolean isCurrentPlayer;
}
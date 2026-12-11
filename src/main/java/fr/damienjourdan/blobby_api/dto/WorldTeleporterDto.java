package fr.damienjourdan.blobby_api.dto;

import fr.damienjourdan.blobby_api.model.Position;
import lombok.Builder;
import lombok.Data;

@Data 
@Builder 
public class WorldTeleporterDto {
    public Long id;
    public Position position;
}
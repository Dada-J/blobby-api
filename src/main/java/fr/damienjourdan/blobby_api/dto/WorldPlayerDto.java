package fr.damienjourdan.blobby_api.dto;

import java.util.UUID;

import fr.damienjourdan.blobby_api.model.Position;
import lombok.Builder;
import lombok.Data;

@Data 
@Builder 
public class WorldPlayerDto {
    public UUID id;
    public String name;
    public Position position;
    public String spriteKeyMe;
    public String spriteKeyOther;
}
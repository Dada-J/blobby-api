package fr.damienjourdan.blobby_api.dto.ws;

import lombok.Builder;
import lombok.Data;
import java.util.List;

import fr.damienjourdan.blobby_api.dto.WorldItemDto;
import fr.damienjourdan.blobby_api.dto.WorldMonsterDto;
import fr.damienjourdan.blobby_api.dto.WorldPlayerDto;

@Data
@Builder
public class WorldStateResponseDto {
    private List<WorldPlayerDto> players;
    private List<WorldMonsterDto> monsters;
    private List<WorldItemDto> items;
}
package fr.damienjourdan.blobby_api.dto.ws;

import lombok.Builder;
import lombok.Data;
import java.util.List;

import fr.damienjourdan.blobby_api.dto.MonsterDto;
import fr.damienjourdan.blobby_api.dto.PlayerDto;

@Data
@Builder
public class WorldStateResponseDto {
    private List<PlayerDto> players;
    private List<MonsterDto> monsters;
}
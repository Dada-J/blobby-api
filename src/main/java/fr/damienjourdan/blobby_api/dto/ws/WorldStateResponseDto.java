package fr.damienjourdan.blobby_api.dto.ws;

import lombok.Builder;
import lombok.Data;
import java.util.List;

@Data
@Builder
public class WorldStateResponseDto {
    private List<PlayerPositionDto> players;
    private List<MonsterPositionDto> monsters;

    @Data
    @Builder
    public static class PlayerPositionDto {
        private Long id;
        private int x;
        private int y;
    }

    @Data
    @Builder
    public static class MonsterPositionDto {
        private Long id;
        private int x;
        private int y;
    }
}
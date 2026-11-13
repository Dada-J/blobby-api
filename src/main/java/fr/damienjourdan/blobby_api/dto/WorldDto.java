package fr.damienjourdan.blobby_api.dto;

import java.util.List;

import fr.damienjourdan.blobby_api.model.Position;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

public class WorldDto {
    @Data 
    @AllArgsConstructor 
    @Builder 
    public static class GetOutput {
        public String worldName;
        public String worldBasePath;
        public String worldFileName;
        public List<MonsterDto> monsters;
        public List<PlayerDto> players;

        @Data
        @Builder
        public static class MonsterDto {
            public String name;
            public Integer currentHp;
            public Position position;
        }

        @Data
        @Builder
        public static class PlayerDto {
            public String name;
            public Position position;
            public Boolean isCurrentPlayer;
        }
    }
}

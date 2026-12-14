package fr.damienjourdan.blobby_api.dto;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

public class WorldDto {
    @Data 
    @AllArgsConstructor 
    @Builder 
    public static class GetOutput {
        public Long worldId;
        public String worldName;
        public String worldBasePath;
        public String worldFileName;
        public List<WorldMonsterDto> monsters;
        public List<WorldPlayerDto> players;
        public List<WorldTeleporterDto> teleporters;
        public List<WorldItemDto> items;
    }
}

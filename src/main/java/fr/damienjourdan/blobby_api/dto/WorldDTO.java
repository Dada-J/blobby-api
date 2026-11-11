package fr.damienjourdan.blobby_api.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

public class WorldDTO {
    @Data 
    @AllArgsConstructor 
    @Builder 
    public static class GetOutput {
        public String worldName;
        public String worldBasePath;
        public String worldFileName;
    }
}

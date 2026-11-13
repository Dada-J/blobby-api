package fr.damienjourdan.blobby_api.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

public class MoveDto {
    @Data 
    @AllArgsConstructor 
    @Builder 
    public static class PostInput {
        @NotNull @PositiveOrZero
        public Integer x;

        @NotNull @PositiveOrZero
        public Integer y;
    }

    @Data 
    @AllArgsConstructor 
    @Builder 
    public static class PostOutput {
        public Integer x;
        public Integer y;
    }
}

package fr.damienjourdan.blobby_api.dto;

import fr.damienjourdan.blobby_api.service.CollisionType;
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
        public Boolean success;
        public String message;
        public CollisionType eventType;
        public Integer x;
        public Integer y;
    }
}

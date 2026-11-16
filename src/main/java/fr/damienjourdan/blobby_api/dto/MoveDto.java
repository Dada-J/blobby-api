package fr.damienjourdan.blobby_api.dto;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonInclude;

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
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class PostOutput {
        private CollisionType type; // FIGHT, MOVE, PICK_UP_ITEM, TELEPORTER, WALL
        private String message;

        private PositionDto refreshPosition;
        private PickUpDescriptionDto pickUpDescription;
        private FightDescriptionDto fightDescription;
        //private TeleporterResultDto teleporterResult;

        @Data
        @Builder
        @JsonInclude(JsonInclude.Include.NON_NULL)
        public static class PositionDto {
            private int x;
            private int y;
        }

        @Data
        @Builder
        @JsonInclude(JsonInclude.Include.NON_NULL)
        public static class PickUpDescriptionDto {
            private String type; // ARMOR_OR_WEAPON, HEALTH, ITEM
            private String name; // LEATHER_APRON, HEALTH, ANABOLIC, SUPER_ANABOLIC
        }

        @Data
        @Builder
        @JsonInclude(JsonInclude.Include.NON_NULL)
        public static class FightDescriptionDto {
            private int damageDealt;
            private int damageReceived;
            private int remainingHp;
            private int opponentRemainingHp;
        }

        // @Data
        // @Builder
        // @JsonInclude(JsonInclude.Include.NON_NULL)
        // public static class TeleporterResultDto {
        //     private List<DestinationDto> destinations;

        //     @Data
        //     @Builder
        //     public static class DestinationDto {
        //         private int id;
        //         private String name; // DUNGEON_1, DUNGEON_2, etc.
        //     }
        // }

        /*
            "type": "", // FIGHT, MOVE, PICK_UP_ITEM, TELEPORTER
            "fightType": "", // PVE, PVP
            "pickUpDescription": {
                "type": "", // ARMOR_OR_WEAPON, HEALTH, ITEM
                "name": "" // LEATHER_APRON, HEALTH, ANABOLIC, SUPER_ANABOLIC
            },
            "fightDescription": {
                "damageDealt": int,
                "damageReceived": int,
                "remainingHp": int,
                "opponentRemainingHp": int
            },
            "refreshPosition": {
                "x": int,
                "y": int
            },
            "message": "",
            "teleporterResult": {
                destionations: [
                    { "id": 1, "name": "DUNGEON_1" },
                    { "id": 2, "name": "DUNGEON_2" }
                ]
            }
        */
    }
}

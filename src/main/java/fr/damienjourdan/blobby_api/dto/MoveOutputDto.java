package fr.damienjourdan.blobby_api.dto;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;

@JsonTypeInfo(
        use = JsonTypeInfo.Id.NAME,
        include = JsonTypeInfo.As.PROPERTY,
        property = "outcome"
)
@JsonSubTypes({
    @JsonSubTypes.Type(value = MoveOutputDto.SimpleMove.class, name = "SIMPLE_MOVE"),
    @JsonSubTypes.Type(value = MoveOutputDto.SimpleMove.class, name = "WALL_MOVE"),
    @JsonSubTypes.Type(value = MoveOutputDto.ItemPickedUp.class, name = "ITEM_PICKED_UP"),
    @JsonSubTypes.Type(value = MoveOutputDto.CombatTriggered.class, name = "COMBAT"),
//     @JsonSubTypes.Type(value = MoveOutputDto.PortalPrompt.class, name = "PORTAL_DESTINATIONS"),
    @JsonSubTypes.Type(value = MoveOutputDto.TeleporterDestination.class, name = "TELEPORTER_DESTINATION")
})
public sealed interface MoveOutputDto permits 
    MoveOutputDto.SimpleMove,
    MoveOutputDto.WallMove,
    MoveOutputDto.ItemPickedUp,
    MoveOutputDto.CombatTriggered,
    MoveOutputDto.TeleporterDestination
//     MoveOutputDto.PortalPrompt
{
    int x();
    int y();

    record SimpleMove(
            int x,
            int y,
            double currentMana
    ) implements MoveOutputDto {}

    record WallMove(
            int x,
            int y
    ) implements MoveOutputDto {}

    record ItemPickedUp(
            int x,
            int y,
            int currentEndurance,
            PlayerDto.PlayerWallet updatedWallet
    ) implements MoveOutputDto {}

    record CombatTriggered(
                int x,
                int y,
                double currentMana,
                int damageDealt,
                int damageReceived,
                int currentEndurance,
                int experienceGained,
                boolean hasLevelUp,
                int levelUpCount,
                int level,
                int currentLevelExperience,
                int maxCurrentLevelExperience,
                int statPointsGained,
                int availableStatPoints
    ) implements MoveOutputDto {}

    record TeleporterDestination(
            int x,
            int y,
            long worldId
    ) implements MoveOutputDto {}

//     record PortalPrompt(
//             int x,
//             int y,
//             String portalId,
//             List<PortalDestinationDto> destinations
//     ) implements MoveOutputDto {}
}
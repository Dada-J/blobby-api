package fr.damienjourdan.blobby_api.dto;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;

import jakarta.annotation.Nullable;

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
    PlayerDto.PlayerSpec playerSpec();
    PlayerDto.PlayerWallet wallet();
    @Nullable String notification();

    record SimpleMove(
        int x,
        int y,
        PlayerDto.PlayerSpec playerSpec,
        PlayerDto.PlayerWallet wallet,
        String notification
    ) implements MoveOutputDto {}

    record WallMove(
        int x,
        int y,
        PlayerDto.PlayerSpec playerSpec,
        PlayerDto.PlayerWallet wallet,
        String notification
    ) implements MoveOutputDto {}

    record ItemPickedUp(
        int x,
        int y,
        PlayerDto.PlayerSpec playerSpec,
        PlayerDto.PlayerWallet wallet,
        String notification
    ) implements MoveOutputDto {}

    record CombatTriggered(
        int x,
        int y,
        int damageDealt,
        int damageReceived,
        int experienceGained,
        boolean hasLevelUp,
        int levelUpCount,
        int statPointsGained,
        PlayerDto.PlayerSpec playerSpec,
        PlayerDto.PlayerWallet wallet,
        String notification
    ) implements MoveOutputDto {}

    record TeleporterDestination(
        int x,
        int y,
        long worldId,
        PlayerDto.PlayerSpec playerSpec,
        PlayerDto.PlayerWallet wallet,
        String notification
    ) implements MoveOutputDto {
        public TeleporterDestination(
            int x,
            int y,
            long worldId,
            PlayerDto.PlayerSpec playerSpec,
            PlayerDto.PlayerWallet wallet
        ) {
            this(x, y, worldId, playerSpec, wallet, null);
        }
    }

//     record PortalPrompt(
//             int x,
//             int y,
//             String portalId,
//             List<PortalDestinationDto> destinations
//     ) implements MoveOutputDto {}
}
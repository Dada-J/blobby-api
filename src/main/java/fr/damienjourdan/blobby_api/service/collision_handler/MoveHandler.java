package fr.damienjourdan.blobby_api.service.collision_handler;

import org.springframework.stereotype.Component;

import fr.damienjourdan.blobby_api.dto.MoveDto;
import fr.damienjourdan.blobby_api.dto.MoveDto.PostOutput.PositionDto;
import fr.damienjourdan.blobby_api.model.Player;
import fr.damienjourdan.blobby_api.model.Position;
import fr.damienjourdan.blobby_api.model.World;
import fr.damienjourdan.blobby_api.repository.PlayerRepository;
import fr.damienjourdan.blobby_api.service.CollisionType;
import fr.damienjourdan.blobby_api.service.ICollisionHandler;
import fr.damienjourdan.blobby_api.service.ws.GameSyncService;

@Component 
public class MoveHandler implements ICollisionHandler {

    private final PlayerRepository playerRepository;
    private final GameSyncService gameSyncService;

    public MoveHandler(PlayerRepository playerRepository, GameSyncService gameSyncService) {
        this.playerRepository = playerRepository;
        this.gameSyncService = gameSyncService;
    }

    @Override
    public CollisionType getSupportedType() { return CollisionType.MOVE; }

    @Override
    public MoveDto.PostOutput handle(Player player, int targetX, int targetY, World world) {

        player.setPosition(Position.builder().x(targetX).y(targetY).build());
        playerRepository.save(player);

        gameSyncService.broadcastWorldState(player);
        
        return MoveDto.PostOutput.builder()
                .message("Promenons nous")
                .type(CollisionType.MOVE)
                .refreshPosition(PositionDto.builder().x(targetX).y(targetY).build())
                .build();
    }
}

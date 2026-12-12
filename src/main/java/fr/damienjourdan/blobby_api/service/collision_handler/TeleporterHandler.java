package fr.damienjourdan.blobby_api.service.collision_handler;

import java.util.List;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;

import org.springframework.stereotype.Component;

import fr.damienjourdan.blobby_api.dto.MoveOutputDto;
import fr.damienjourdan.blobby_api.model.Player;
import fr.damienjourdan.blobby_api.model.Position;
import fr.damienjourdan.blobby_api.model.Teleporter;
import fr.damienjourdan.blobby_api.model.World;
import fr.damienjourdan.blobby_api.repository.PlayerRepository;
import fr.damienjourdan.blobby_api.repository.TeleporterRepository;
import fr.damienjourdan.blobby_api.service.CollisionType;
import fr.damienjourdan.blobby_api.service.ICollisionHandler;
import fr.damienjourdan.blobby_api.service.PositionService;
import fr.damienjourdan.blobby_api.service.ws.GameSyncService;

@Component 
public class TeleporterHandler implements ICollisionHandler {
    private final PlayerRepository playerRepository;
    private final TeleporterRepository teleporterRepository;
    private final GameSyncService gameSyncService;
    private final PositionService positionService;

    public TeleporterHandler(PlayerRepository playerRepository, TeleporterRepository teleporterRepository, GameSyncService gameSyncService, PositionService positionService) {
        this.playerRepository = playerRepository;
        this.teleporterRepository = teleporterRepository;
        this.gameSyncService = gameSyncService;
        this.positionService = positionService;
    }

    @Override
    public CollisionType getSupportedType() { return CollisionType.TELEPORTER; }

    @Override
    public MoveOutputDto handle(Player player, int targetX, int targetY, World world) {

        Teleporter teleporter = teleporterRepository.findByPositionXAndPositionYAndWorldSource(targetX, targetY, world).orElseThrow();
        Set<World> worlds = teleporter.getWorldTargets();

        if (worlds.size() == 1) {
            World newWorld = worlds.iterator().next();

            List<Position> list = positionService.findAvailiablePositions(newWorld);
            int randomIndex = ThreadLocalRandom.current().nextInt(list.size());

            player.setPosition(list.get(randomIndex));
            player.setWorld(newWorld);
            Player playerSaved = playerRepository.save(player);
            gameSyncService.broadcastWorldState(playerSaved);
            gameSyncService.broadcastWorldState(player);

            return new MoveOutputDto.TeleporterDestination(
                targetX,
                targetY,
                playerSaved.getWorld().getId()
            );
        }

        gameSyncService.broadcastWorldState(player);
        
        return new MoveOutputDto.SimpleMove(
            player.getPosition().getX(),
            player.getPosition().getY()
        );
    }
}

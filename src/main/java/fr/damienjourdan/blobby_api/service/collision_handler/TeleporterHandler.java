package fr.damienjourdan.blobby_api.service.collision_handler;

import java.util.Set;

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
import fr.damienjourdan.blobby_api.service.PlayerService;
import fr.damienjourdan.blobby_api.service.PositionService;
import fr.damienjourdan.blobby_api.service.ws.GameSyncService;
import lombok.RequiredArgsConstructor;

@Component 
@RequiredArgsConstructor
public class TeleporterHandler implements ICollisionHandler {
    private final PlayerRepository playerRepository;
    private final TeleporterRepository teleporterRepository;
    private final GameSyncService gameSyncService;
    private final PositionService positionService;
	private final PlayerService playerService;

    @Override
    public CollisionType getSupportedType() { return CollisionType.TELEPORTER; }

    @Override
    public Integer getManaCost() { return 1; }

    @Override
    public MoveOutputDto handle(Player player, int targetX, int targetY, World world) {
        double remainingMana = player.getCurrentMana() - this.getManaCost();

        if (remainingMana < 0) {
            return new MoveOutputDto.SimpleMove(
                player.getPosition().getX(),
                player.getPosition().getY(),
                playerService.findSpec(player.getId()),
                playerService.findWallet(player.getId()),
                "Tu ne disposes pas d'assez de mana pour te téléporter"
            );
        }

        player.setCurrentMana(remainingMana);

        Teleporter teleporter = teleporterRepository.findByPositionXAndPositionYAndWorldSource(targetX, targetY, world).orElseThrow();
        Set<World> worlds = teleporter.getWorldTargets();

        if (worlds.size() == 1) {
            World newWorld = worlds.iterator().next();

            Position newPosition = positionService.findRandomAvailiablePosition(newWorld);

            player.setPosition(newPosition);
            player.setWorld(newWorld);
            Player playerSaved = playerRepository.save(player);
            gameSyncService.broadcastWorldState(world);
            gameSyncService.broadcastWorldState(newWorld);

            return new MoveOutputDto.TeleporterDestination(
                targetX,
                targetY,
                playerSaved.getWorld().getId(),
                playerService.findSpec(player.getId()),
                playerService.findWallet(player.getId()),
                "Te voila au niveau : " + newWorld.getName()
            );
        }

        gameSyncService.broadcastWorldState(world);
        
        return new MoveOutputDto.SimpleMove(
            player.getPosition().getX(),
            player.getPosition().getY(),
            playerService.findSpec(player.getId()),
            playerService.findWallet(player.getId()),
            ""
        );
    }
}

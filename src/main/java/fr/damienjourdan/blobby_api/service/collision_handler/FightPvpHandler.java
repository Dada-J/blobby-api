package fr.damienjourdan.blobby_api.service.collision_handler;

import org.springframework.stereotype.Component;

import fr.damienjourdan.blobby_api.dto.MoveOutputDto;
import fr.damienjourdan.blobby_api.model.Player;
import fr.damienjourdan.blobby_api.model.World;
import fr.damienjourdan.blobby_api.repository.PlayerRepository;
import fr.damienjourdan.blobby_api.service.CollisionType;
import fr.damienjourdan.blobby_api.service.ICollisionHandler;
import fr.damienjourdan.blobby_api.service.PlayerService;
import fr.damienjourdan.blobby_api.service.ws.GameSyncService;
import lombok.RequiredArgsConstructor;

@Component 
@RequiredArgsConstructor
public class FightPvpHandler implements ICollisionHandler {
    private final PlayerRepository playerRepository;
	private final PlayerService playerService;
    private final GameSyncService gameSyncService;

    @Override
    public CollisionType getSupportedType() { return CollisionType.FIGHT_PVP; }

    @Override
    public Integer getManaCost() { return 3; }

    @Override
    public MoveOutputDto handle(Player player, int targetX, int targetY, World world) {
        Player otherPlayer = playerRepository.findByWorldAndPositionXAndPositionY(world, targetX, targetY).orElseThrow();
        double remainingMana = player.getCurrentMana() - this.getManaCost();

        if (
            player.getCurrentEndurance() <= 0 || 
            otherPlayer.getCurrentEndurance() <= 0 || 
            remainingMana <= 0
        ) {
            return new MoveOutputDto.SimpleMove(
                player.getPosition().getX(),
                player.getPosition().getY(),
                playerService.findSpec(player.getId()),
                playerService.findWallet(player.getId())
            );
        }

        otherPlayer.setCurrentEndurance(0);
        player.setCurrentMana(remainingMana);
        playerRepository.save(player);
        playerRepository.save(otherPlayer);
        gameSyncService.broadcastWorldState(world);

        return new MoveOutputDto.CombatTriggered(
            player.getPosition().getX(),
            player.getPosition().getY(),
            0,
            0,
            0,
            false,
            0,
            0,
            playerService.findSpec(player.getId()),
            playerService.findWallet(player.getId())
        );
    }
}

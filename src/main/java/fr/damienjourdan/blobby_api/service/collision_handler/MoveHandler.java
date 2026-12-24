package fr.damienjourdan.blobby_api.service.collision_handler;

import org.springframework.stereotype.Component;

import fr.damienjourdan.blobby_api.dto.MoveOutputDto;
import fr.damienjourdan.blobby_api.model.Player;
import fr.damienjourdan.blobby_api.model.Position;
import fr.damienjourdan.blobby_api.model.World;
import fr.damienjourdan.blobby_api.repository.PlayerRepository;
import fr.damienjourdan.blobby_api.service.CollisionType;
import fr.damienjourdan.blobby_api.service.ICollisionHandler;
import fr.damienjourdan.blobby_api.service.PlayerService;
import fr.damienjourdan.blobby_api.service.ws.GameSyncService;
import lombok.RequiredArgsConstructor;

@Component 
@RequiredArgsConstructor
public class MoveHandler implements ICollisionHandler {
    private final PlayerRepository playerRepository;
    private final GameSyncService gameSyncService;
	private final PlayerService playerService;

    @Override
    public CollisionType getSupportedType() { return CollisionType.MOVE; }

    @Override
    public Integer getManaCost() { return 1; }

    @Override
    public MoveOutputDto handle(Player player, int targetX, int targetY, World world) {
        double remainingMana = player.getCurrentMana() - this.getManaCost();

        if (remainingMana < 0 || (player.getPosition().getX() == targetX && player.getPosition().getY() == targetY)) {
            return new MoveOutputDto.SimpleMove(
                player.getPosition().getX(),
                player.getPosition().getY(),
                playerService.findSpec(player.getId()),
                playerService.findWallet(player.getId()),
                "Tu ne disposes pas d'assez de mana pour te déplacer"
            );
        }

        player.setCurrentMana(remainingMana);
        player.setPosition(Position.builder().x(targetX).y(targetY).build());
        playerRepository.save(player);

        gameSyncService.broadcastWorldState(world);
        
        return new MoveOutputDto.SimpleMove(
            targetX,
            targetY,
            playerService.findSpec(player.getId()),
            playerService.findWallet(player.getId()),
            "Promenons nous dans le donjon"
        );
    }
}

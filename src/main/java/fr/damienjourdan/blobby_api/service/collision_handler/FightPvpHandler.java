package fr.damienjourdan.blobby_api.service.collision_handler;

import org.springframework.stereotype.Component;

import fr.damienjourdan.blobby_api.dto.MoveOutputDto;
import fr.damienjourdan.blobby_api.model.Player;
import fr.damienjourdan.blobby_api.model.World;
import fr.damienjourdan.blobby_api.repository.PlayerRepository;
import fr.damienjourdan.blobby_api.service.CollisionType;
import fr.damienjourdan.blobby_api.service.ICollisionHandler;
import fr.damienjourdan.blobby_api.util.LevelCurve;
import lombok.RequiredArgsConstructor;

@Component 
@RequiredArgsConstructor
public class FightPvpHandler implements ICollisionHandler {
    private final PlayerRepository playerRepository;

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
                player.getCurrentMana()
            );
        }

        player.setCurrentMana(remainingMana);
        playerRepository.save(player);

        return new MoveOutputDto.CombatTriggered(
            player.getPosition().getX(),
            player.getPosition().getY(),
            player.getCurrentMana(),
            0,
            0,
            player.getCurrentEndurance(),
            0,
            false,
            0,
            player.getLevel(),
            player.getCurrentLevelExperience(),
            LevelCurve.xpRequiredForNextLevel(player.getLevel()),
            0,
            player.getAvailableStatPoints()
        );
    }
}

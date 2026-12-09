package fr.damienjourdan.blobby_api.service.collision_handler;

import org.springframework.stereotype.Component;

import fr.damienjourdan.blobby_api.dto.MoveOutputDto;
import fr.damienjourdan.blobby_api.model.Player;
import fr.damienjourdan.blobby_api.model.World;
import fr.damienjourdan.blobby_api.service.CollisionType;
import fr.damienjourdan.blobby_api.service.ICollisionHandler;
import fr.damienjourdan.blobby_api.util.LevelCurve;

@Component 
public class FightPvpHandler implements ICollisionHandler {
    @Override
    public CollisionType getSupportedType() { return CollisionType.FIGHT_PVP; }

    @Override
    public MoveOutputDto handle(Player player, int targetX, int targetY, World world) {

        //trouver le joueur & le rosifier

        return new MoveOutputDto.CombatTriggered(
            player.getPosition().getX(),
            player.getPosition().getY(),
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

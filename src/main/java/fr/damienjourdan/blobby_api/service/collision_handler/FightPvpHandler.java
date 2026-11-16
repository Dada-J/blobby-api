package fr.damienjourdan.blobby_api.service.collision_handler;

import org.springframework.stereotype.Component;

import fr.damienjourdan.blobby_api.dto.MoveDto;
import fr.damienjourdan.blobby_api.dto.MoveDto.PostOutput.FightDescriptionDto;
import fr.damienjourdan.blobby_api.model.Player;
import fr.damienjourdan.blobby_api.model.World;
import fr.damienjourdan.blobby_api.service.CollisionType;
import fr.damienjourdan.blobby_api.service.ICollisionHandler;

@Component 
public class FightPvpHandler implements ICollisionHandler {
    @Override
    public CollisionType getSupportedType() { return CollisionType.FIGHT_PVP; }

    @Override
    public MoveDto.PostOutput handle(Player player, int targetX, int targetY, World world) {

        //trouver le joueur & le rosifier

        return MoveDto.PostOutput.builder()
                .message("Joueur devant toi")
                .type(CollisionType.FIGHT_PVP)
                .fightDescription(FightDescriptionDto.builder()
                    .damageReceived(0)
                    .damageDealt(0)
                    .remainingHp(100)
                    .opponentRemainingHp(0)
                    .build()
                )
                .build();
    }
}

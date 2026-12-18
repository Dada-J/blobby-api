package fr.damienjourdan.blobby_api.service.collision_handler;

import org.springframework.stereotype.Component;

import fr.damienjourdan.blobby_api.dto.MoveOutputDto;
import fr.damienjourdan.blobby_api.model.Player;
import fr.damienjourdan.blobby_api.model.World;
import fr.damienjourdan.blobby_api.service.CollisionType;
import fr.damienjourdan.blobby_api.service.ICollisionHandler;

@Component 
public class WallHandler implements ICollisionHandler {
    @Override
    public CollisionType getSupportedType() { return CollisionType.WALL; }
    
    @Override
    public Integer getManaCost() { return 0; }

    @Override
    public MoveOutputDto handle(Player player, int targetX, int targetY, World world) {
        return new MoveOutputDto.WallMove(
            targetX,
            targetY
        );
    }
}

package fr.damienjourdan.blobby_api.service.collision_handler;

import org.springframework.stereotype.Component;

import fr.damienjourdan.blobby_api.dto.MoveDto;
import fr.damienjourdan.blobby_api.model.Player;
import fr.damienjourdan.blobby_api.model.World;
import fr.damienjourdan.blobby_api.service.CollisionType;
import fr.damienjourdan.blobby_api.service.ICollisionHandler;

@Component 
public class PveHandler implements ICollisionHandler {
    @Override
    public CollisionType getSupportedType() { return CollisionType.PLAYER; }

    @Override
    public MoveDto.PostOutput handle(Player player, int targetX, int targetY, World world) {
        return MoveDto.PostOutput.builder()
                .success(false)
                .message("Monstre devant toi")
                .eventType(CollisionType.MONSTER)
                .build();
    }
}

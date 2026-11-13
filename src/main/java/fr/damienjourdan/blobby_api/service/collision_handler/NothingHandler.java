package fr.damienjourdan.blobby_api.service.collision_handler;

import org.springframework.stereotype.Component;

import fr.damienjourdan.blobby_api.dto.MoveDto;
import fr.damienjourdan.blobby_api.model.Player;
import fr.damienjourdan.blobby_api.model.Position;
import fr.damienjourdan.blobby_api.model.World;
import fr.damienjourdan.blobby_api.repository.PlayerRepository;
import fr.damienjourdan.blobby_api.service.CollisionType;
import fr.damienjourdan.blobby_api.service.ICollisionHandler;

@Component 
public class NothingHandler implements ICollisionHandler {

    private final PlayerRepository playerRepository;

    public NothingHandler(PlayerRepository playerRepository) {
        this.playerRepository = playerRepository;
    }

    @Override
    public CollisionType getSupportedType() { return CollisionType.NOTHING; }

    @Override
    public MoveDto.PostOutput handle(Player player, int targetX, int targetY, World world) {

        player.setPosition(Position.builder().x(targetX).y(targetY).build());
        playerRepository.save(player);
        
        return MoveDto.PostOutput.builder()
                .success(true)
                .message("Promenons nous")
                .eventType(CollisionType.NOTHING)
                .x(targetX)
                .y(targetY)
                .build();
    }
}

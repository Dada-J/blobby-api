package fr.damienjourdan.blobby_api.service.collision_handler;

import org.springframework.stereotype.Component;

import fr.damienjourdan.blobby_api.dto.MoveDto;
import fr.damienjourdan.blobby_api.dto.MoveDto.PostOutput.PositionDto;
import fr.damienjourdan.blobby_api.model.Player;
import fr.damienjourdan.blobby_api.model.Position;
import fr.damienjourdan.blobby_api.model.World;
import fr.damienjourdan.blobby_api.repository.PlayerRepository;
import fr.damienjourdan.blobby_api.service.CollisionType;
import fr.damienjourdan.blobby_api.service.ICollisionHandler;

@Component 
public class PickUpItemHandler implements ICollisionHandler {

    private final PlayerRepository playerRepository;

    public PickUpItemHandler(PlayerRepository playerRepository) {
        this.playerRepository = playerRepository;
    }

    @Override
    public CollisionType getSupportedType() { return CollisionType.PICK_UP_ITEM; }

    @Override
    public MoveDto.PostOutput handle(Player player, int targetX, int targetY, World world) {

        player.setPosition(Position.builder().x(targetX).y(targetY).build());
        playerRepository.save(player);
        
        return MoveDto.PostOutput.builder()
                .message("Vous avez récupéré un objet")
                .type(CollisionType.PICK_UP_ITEM)
                .refreshPosition(PositionDto.builder().x(targetX).y(targetY).build())
                .build();
    }
}

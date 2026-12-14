package fr.damienjourdan.blobby_api.service.collision_handler;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

import org.springframework.stereotype.Component;

import fr.damienjourdan.blobby_api.dto.MoveOutputDto;
import fr.damienjourdan.blobby_api.model.ItemInstance;
import fr.damienjourdan.blobby_api.model.Player;
import fr.damienjourdan.blobby_api.model.Position;
import fr.damienjourdan.blobby_api.model.World;
import fr.damienjourdan.blobby_api.repository.ItemInstanceRepository;
import fr.damienjourdan.blobby_api.repository.PlayerRepository;
import fr.damienjourdan.blobby_api.service.CollisionType;
import fr.damienjourdan.blobby_api.service.ICollisionHandler;
import fr.damienjourdan.blobby_api.service.PositionService;
import fr.damienjourdan.blobby_api.service.ws.GameSyncService;

@Component 
public class PickUpItemHandler implements ICollisionHandler {

    private final ItemInstanceRepository itemInstanceRepository;
    private final GameSyncService gameSyncService;
    private final PositionService positionService;
    private final PlayerRepository playerRepository;

    public PickUpItemHandler(
        ItemInstanceRepository itemInstanceRepository, 
        GameSyncService gameSyncService, 
        PositionService positionService,
        PlayerRepository playerRepository
    ) {
        this.itemInstanceRepository = itemInstanceRepository;
        this.gameSyncService = gameSyncService;
        this.positionService = positionService;
        this.playerRepository = playerRepository;
    }

    @Override
    public CollisionType getSupportedType() { return CollisionType.PICK_UP_ITEM; }

    @Override
    public MoveOutputDto handle(Player player, int targetX, int targetY, World world) {
        ItemInstance currentItem = itemInstanceRepository.findByWorldAndPositionXAndPositionY(world, targetX, targetY).orElseThrow();

        List<Position> list = positionService.findAvailiablePositions(world);
        int randomIndex = ThreadLocalRandom.current().nextInt(list.size());
        currentItem.setPosition(list.get(randomIndex));
        itemInstanceRepository.save(currentItem);

        player.setPosition(Position.builder().x(targetX).y(targetY).build());
        playerRepository.save(player);

        gameSyncService.broadcastWorldState(world);
        
        return new MoveOutputDto.ItemPickedUp(
            targetX,
            targetY
        );
    }
}

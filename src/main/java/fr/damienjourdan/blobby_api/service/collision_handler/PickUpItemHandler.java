package fr.damienjourdan.blobby_api.service.collision_handler;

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
import fr.damienjourdan.blobby_api.service.PickUpItemService;
import fr.damienjourdan.blobby_api.service.PlayerService;
import fr.damienjourdan.blobby_api.service.PositionService;
import fr.damienjourdan.blobby_api.service.item.ItemService;
import fr.damienjourdan.blobby_api.service.ws.GameSyncService;
import lombok.RequiredArgsConstructor;

@Component 
@RequiredArgsConstructor
public class PickUpItemHandler implements ICollisionHandler {
    private final ItemInstanceRepository itemInstanceRepository;
    private final GameSyncService gameSyncService;
    private final PositionService positionService;
    private final PlayerRepository playerRepository;
    private final PickUpItemService pickUpItemService;
	private final PlayerService playerService;
	private final ItemService itemService;

    @Override
    public CollisionType getSupportedType() { return CollisionType.PICK_UP_ITEM; }

    @Override
    public Integer getManaCost() { return 1; }

    @Override
    public MoveOutputDto handle(Player player, int targetX, int targetY, World world) {
        double remainingMana = player.getCurrentMana() - this.getManaCost();

        if (remainingMana < 0) {
            return new MoveOutputDto.SimpleMove(
                player.getPosition().getX(),
                player.getPosition().getY(),
                playerService.findSpec(player.getId()),
                playerService.findWallet(player.getId()),
                "Tu ne disposes pas d'assez de mana pour récupérer cet objet"
            );
        }

        player.setCurrentMana(remainingMana);

        ItemInstance currentItem = itemInstanceRepository.findByWorldAndPositionXAndPositionY(world, targetX, targetY).orElseThrow();
        Position newPosition = positionService.findRandomAvailiablePosition(world);

        currentItem.setPosition(newPosition);

        if (null != currentItem.getItem().getWalletCategory()) {
            currentItem.setItem(itemService.findRandomItemByWalletCategory(currentItem.getItem().getWalletCategory()));
        }

        itemInstanceRepository.save(currentItem);

        pickUpItemService.handle(player, currentItem);

        player.setPosition(Position.builder().x(targetX).y(targetY).build());
        playerRepository.save(player);

        gameSyncService.broadcastWorldState(world);
        
        return new MoveOutputDto.ItemPickedUp(
            targetX,
            targetY,
            playerService.findSpec(player.getId()),
            playerService.findWallet(player.getId()),
            "Tu viens de ramasser l'objet : " + currentItem.getItem().getName()
        );
    }
}

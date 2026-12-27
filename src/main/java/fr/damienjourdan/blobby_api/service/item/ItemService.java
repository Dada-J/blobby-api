package fr.damienjourdan.blobby_api.service.item;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import fr.damienjourdan.blobby_api.model.Item;
import fr.damienjourdan.blobby_api.model.Player;
import fr.damienjourdan.blobby_api.model.PlayerWallet;
import fr.damienjourdan.blobby_api.model.type.ItemInternalName;
import fr.damienjourdan.blobby_api.model.type.WalletCategory;
import fr.damienjourdan.blobby_api.repository.ItemRepository;
import fr.damienjourdan.blobby_api.repository.PlayerRepository;
import fr.damienjourdan.blobby_api.repository.PlayerWalletRepository;

@Service 
public class ItemService {
    private final ItemRepository itemRepository;
    private final PlayerRepository playerRepository;
    private final PlayerWalletRepository playerWalletRepository;
    private final Map<ItemInternalName, IItemHandler> handlersMap;

    public ItemService(
        ItemRepository itemRepository,
        PlayerRepository playerRepository,
        PlayerWalletRepository playerWalletRepository,
        List<IItemHandler> handlers
    ) {
        this.itemRepository = itemRepository;
        this.playerRepository = playerRepository;
        this.playerWalletRepository = playerWalletRepository;
        this.handlersMap = handlers.stream().collect(Collectors.toMap(h -> h.getSupportedType(), h -> h));
    }

    public Item findRandomItemByWalletCategory(WalletCategory walletCategory) {
        List<Item> items = itemRepository.findAllByWalletCategory(walletCategory);
        int randomIndex = ThreadLocalRandom.current().nextInt(items.size());
        
        return items.get(randomIndex);
    }

    public Boolean useItemWallet(UUID playerId, Long playerWalletLineId) {
        Player player = playerRepository.findById(playerId).orElseThrow();
        PlayerWallet pw = playerWalletRepository.findById(playerWalletLineId).orElseThrow();

        if (player.equals(pw.getPlayer())) {
            Item item = pw.getItem();

            switch (item.getWalletCategory()) {
                case WEAPON:
                    
                    break;
                case ARMOR:
                    
                    break;
                case ITEM:
                        IItemHandler handler = handlersMap.get(item.getInternalName());

                        if (handler == null) {
                            throw new IllegalStateException("Aucun gestionnaire trouvé pour l'objet : " + item.getName());
                        }

                        handler.handle(player, pw);
                    break;
            
                default:
                    break;
            }
        }

        return true;
    }

    public Boolean deleteItemWallet(UUID playerId, Long playerWalletLineId) {
        Player player = playerRepository.findById(playerId).orElseThrow();
        PlayerWallet pw = playerWalletRepository.findById(playerWalletLineId).orElseThrow();

        if (player.equals(pw.getPlayer())) {
            playerWalletRepository.delete(pw);
            return true;
        }

        return false;
    }
}

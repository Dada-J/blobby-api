package fr.damienjourdan.blobby_api.service;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

import org.springframework.stereotype.Service;

import fr.damienjourdan.blobby_api.model.Item;
import fr.damienjourdan.blobby_api.model.WalletCategory;
import fr.damienjourdan.blobby_api.repository.ItemRepository;
import lombok.RequiredArgsConstructor;

@Service 
@RequiredArgsConstructor
public class ItemService {
    private final ItemRepository itemRepository;

    public Item findRandomItemByWalletCategory(WalletCategory walletCategory) {
        List<Item> items = itemRepository.findAllByWalletCategory(walletCategory);
        int randomIndex = ThreadLocalRandom.current().nextInt(items.size());
        
        return items.get(randomIndex);
    }
}

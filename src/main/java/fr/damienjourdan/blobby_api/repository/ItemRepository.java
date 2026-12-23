package fr.damienjourdan.blobby_api.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import fr.damienjourdan.blobby_api.model.Item;
import fr.damienjourdan.blobby_api.model.type.WalletCategory;

public interface ItemRepository extends JpaRepository<Item, Long> {
    List<Item> findAllByWalletCategory(WalletCategory walletCategory);
}

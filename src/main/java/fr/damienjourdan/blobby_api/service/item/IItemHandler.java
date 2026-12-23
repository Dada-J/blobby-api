package fr.damienjourdan.blobby_api.service.item;

import fr.damienjourdan.blobby_api.model.Player;
import fr.damienjourdan.blobby_api.model.PlayerWallet;
import fr.damienjourdan.blobby_api.model.type.ItemInternalName;

public interface IItemHandler {
    ItemInternalName getSupportedType();

    void handle(Player player, PlayerWallet pw);
}

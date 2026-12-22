package fr.damienjourdan.blobby_api.service.item;

import fr.damienjourdan.blobby_api.model.Player;
import fr.damienjourdan.blobby_api.model.PlayerWallet;

public interface IItemHandler {
    String getSupportedType();

    void handle(Player player, PlayerWallet pw);
}

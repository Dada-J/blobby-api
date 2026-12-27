package fr.damienjourdan.blobby_api.service.item.item_handler;

import org.springframework.stereotype.Component;

import fr.damienjourdan.blobby_api.model.Player;
import fr.damienjourdan.blobby_api.model.PlayerWallet;
import fr.damienjourdan.blobby_api.model.type.ItemInternalName;
import fr.damienjourdan.blobby_api.repository.PlayerRepository;
import fr.damienjourdan.blobby_api.repository.PlayerWalletRepository;
import fr.damienjourdan.blobby_api.service.item.IItemHandler;
import fr.damienjourdan.blobby_api.service.ws.GameSyncService;
import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class SuperNanabolisantHandler implements IItemHandler {
    private final PlayerRepository playerRepository;
    private final PlayerWalletRepository playerWalletRepository;
    private final GameSyncService gameSyncService;

    @Override
    public ItemInternalName getSupportedType() { return ItemInternalName.SUPER_NANABOLISANT; }

    @Override
    public void handle(Player player, PlayerWallet pw) {
        Integer qt = pw.getQuantity();
        Integer currentEndurance = player.getCurrentEndurance();

        if (currentEndurance < player.getEndurance()) {
            player.setCurrentEndurance(player.getEndurance());
            playerRepository.save(player);

            if (qt > 1) {
                pw.setQuantity(qt - 1);
                playerWalletRepository.save(pw);
            } else {
                playerWalletRepository.delete(pw);
            }

            gameSyncService.broadcastWorldState(player.getWorld());
        }
    }
}

package fr.damienjourdan.blobby_api.service;

import java.util.Optional;
import java.util.concurrent.ThreadLocalRandom;

import org.springframework.stereotype.Service;

import fr.damienjourdan.blobby_api.model.Item;
import fr.damienjourdan.blobby_api.model.ItemInstance;
import fr.damienjourdan.blobby_api.model.Player;
import fr.damienjourdan.blobby_api.model.PlayerWallet;
import fr.damienjourdan.blobby_api.repository.PlayerRepository;
import fr.damienjourdan.blobby_api.repository.PlayerWalletRepository;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class PickUpItemService {
    private final PlayerRepository playerRepository;
    private final PlayerWalletRepository playerWalletRepository;

    public void handle(Player player, ItemInstance item) {
        
        switch (item.getItem().getWalletCategory()) {
            case ARMOR:
            case WEAPON:
            case ITEM:
            case USELESS:
                this.stackItem(player, item);
                break;
            case null:
                this.useNanabolisant(player, item);
                break;
            default:
                break;
        }

        /* 
            Nanabolisant
                - ajouter des points de vies au joueur
                - vérifier si point de vie au max

            Namphé
                - ajouter à la besace

            Arme / Armure
                - ajouter à la besace

            Objet à stocker : 
                - Vérifier si assez de stockage dans Arme/Armure et objet 
                - Certain objet peuvent se cumuler, si trop cumulé alors nouvelle ligne dans la besace

            Si objet non ramassé alors le laisser sur place
            Sinon générer un objet de la même catégorie et le déplacer
                Générer un objet compatible avec le monde
            Si pas assez de place proposer de jeter un objet de la même catégorie
                Pour les objet cumulable, il faudra tous les jeter  

            Objet qui ne servent à rien
                - ajouter à la besace
                    ils ne sont pas cumulable
                    on peut en avoir autant que l'on veut

        */

    }

    public void useNanabolisant(Player player, ItemInstance item) {
        if (player.getCurrentEndurance() == player.getEndurance()) {
            return;
        }

        double healRatio = ThreadLocalRandom.current().nextDouble(0.20, 0.30);

        // Au moins 1 PV soigné si le ratio arrondi à 0 sur un petit maxHp
        int healAmount = Math.max(1, (int) Math.round(player.getEndurance() * healRatio));

        int newEndurance = Math.min(player.getEndurance(), player.getCurrentEndurance() + healAmount);

        player.setCurrentEndurance(newEndurance);
        playerRepository.save(player);
    }

    public void stackItem(Player player, ItemInstance itemI) {
        if (player == null || itemI == null || itemI.getItem() == null) {
            return;
        }

        Item item = itemI.getItem();
        int maxCategorySlots = player.getWalletType().getCapacityFor(item.getWalletCategory());
        int currentCategorySlots = playerWalletRepository.countByPlayerIdAndItemWalletCategory(player.getId(), item.getWalletCategory());

        Optional<PlayerWallet> existingWalletOpt = playerWalletRepository.findFirstByPlayerIdAndItemId(player.getId(), item.getId());

        if (existingWalletOpt.isPresent() && isStackable(item)) {
            incrementExistingStack(existingWalletOpt.get(), item);
            return;
        }

        if (currentCategorySlots >= maxCategorySlots) {
            return;
        }

        createNewWalletEntry(player, item);
    }

    private boolean isStackable(Item item) {
        return item.getMaxStackable() > 0;
    }

    private void incrementExistingStack(PlayerWallet wallet, Item item) {
        if (wallet.getQuantity() >= item.getMaxStackable()) {
            return;
        }
        wallet.setQuantity(wallet.getQuantity() + 1);
        playerWalletRepository.save(wallet);
    }

    private void createNewWalletEntry(Player player, Item item) {
        PlayerWallet newWalletLine = new PlayerWallet(player, item, 1);
        playerWalletRepository.save(newWalletLine);
    }
}
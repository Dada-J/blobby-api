package fr.damienjourdan.blobby_api.repository;

import fr.damienjourdan.blobby_api.model.PlayerWallet;
import fr.damienjourdan.blobby_api.model.type.WalletCategory;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PlayerWalletRepository extends JpaRepository<PlayerWallet, Long> {

    List<PlayerWallet> findAllByPlayerId(Long playerId);
    List<PlayerWallet> findAllByPlayerIdAndItemWalletCategory(Long playerId, WalletCategory category);

    List<PlayerWallet> findAllByPlayerIdAndItemId(Long playerId, Long itemId);

    int countByPlayerIdAndItemWalletCategory(Long playerId, WalletCategory category);
    Optional<PlayerWallet> findFirstByPlayerIdAndItemId(Long playerId, Long itemId);
}
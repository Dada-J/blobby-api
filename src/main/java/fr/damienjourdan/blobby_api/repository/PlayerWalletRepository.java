package fr.damienjourdan.blobby_api.repository;

import fr.damienjourdan.blobby_api.model.PlayerWallet;
import fr.damienjourdan.blobby_api.model.type.WalletCategory;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PlayerWalletRepository extends JpaRepository<PlayerWallet, Long> {

    List<PlayerWallet> findAllByPlayerId(UUID playerId);
    List<PlayerWallet> findAllByPlayerIdAndItemWalletCategory(UUID playerId, WalletCategory category);

    List<PlayerWallet> findAllByPlayerIdAndItemId(UUID playerId, Long itemId);

    int countByPlayerIdAndItemWalletCategory(UUID playerId, WalletCategory category);
    Optional<PlayerWallet> findFirstByPlayerIdAndItemId(UUID playerId, Long itemId);
}
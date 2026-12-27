package fr.damienjourdan.blobby_api.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import fr.damienjourdan.blobby_api.model.Player;
import fr.damienjourdan.blobby_api.model.World;

public interface PlayerRepository extends JpaRepository<Player, UUID> {
    List<Player> findByWorld(World world);
    Optional<Player> findByName(String name);
    List<Player> findByWorldAndIdNot(World world, UUID playerId);
    Optional<Player> findByWorldAndPositionXAndPositionY(World world, Integer x, Integer y);
    Boolean existsByWorldAndIdNotAndPositionXAndPositionY(World world, UUID playerId, Integer x, Integer y);
    Boolean existsByName(String name);
}

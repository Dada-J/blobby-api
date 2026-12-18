package fr.damienjourdan.blobby_api.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import fr.damienjourdan.blobby_api.model.Player;
import fr.damienjourdan.blobby_api.model.World;

public interface PlayerRepository extends JpaRepository<Player, Long> {
    List<Player> findByWorld(World world);
    Optional<Player> findByName(String name);
    List<Player> findByWorldAndIdNot(World world, Long playerId);
    Optional<Player> findByWorldAndPositionXAndPositionY(World world, Integer x, Integer y);
    Boolean existsByWorldAndIdNotAndPositionXAndPositionY(World world, Long playerId, Integer x, Integer y);
    Boolean existsByName(String name);
}

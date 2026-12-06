package fr.damienjourdan.blobby_api.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import fr.damienjourdan.blobby_api.model.Player;
import fr.damienjourdan.blobby_api.model.World;

@Repository 
public interface PlayerRepository extends JpaRepository<Player, Long> {
    List<Player> findByWorld(World world);
    Optional<Player> findByName(String name);
    List<Player> findByWorldAndIdNot(World world, Long playerId);
    Boolean existsByWorldAndIdNotAndPositionXAndPositionY(World world, Long playerId, Integer x, Integer y);
    Boolean existsByName(String name);
}

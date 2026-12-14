package fr.damienjourdan.blobby_api.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import fr.damienjourdan.blobby_api.model.ItemInstance;
import fr.damienjourdan.blobby_api.model.World;

public interface ItemInstanceRepository extends JpaRepository<ItemInstance, Long> {
    List<ItemInstance> findByWorld(World world);
    Optional<ItemInstance> findByWorldAndPositionXAndPositionY(World world, Integer x, Integer y);
    Boolean existsByWorldAndPositionXAndPositionY(World world, Integer x, Integer y);
}

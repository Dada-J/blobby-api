package fr.damienjourdan.blobby_api.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import fr.damienjourdan.blobby_api.model.Teleporter;
import fr.damienjourdan.blobby_api.model.World;

public interface TeleporterRepository extends JpaRepository<Teleporter, Long> {
    List<Teleporter> findByWorldSource(World world);
    Optional<Teleporter> findByPositionXAndPositionYAndWorldSource(Integer x, Integer y, World world);
    Boolean existsByWorldSourceAndPositionXAndPositionY(World world, Integer x, Integer y);
}

package fr.damienjourdan.blobby_api.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import fr.damienjourdan.blobby_api.model.World;

public interface WorldRepository extends JpaRepository<World, Long> {

}

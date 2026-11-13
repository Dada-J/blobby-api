package fr.damienjourdan.blobby_api.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import fr.damienjourdan.blobby_api.model.MonsterInstance;
import fr.damienjourdan.blobby_api.model.World;

@Repository 
public interface MonsterInstanceRepository extends JpaRepository<MonsterInstance, Long> {
    List<MonsterInstance> findByWorld(World world);
}

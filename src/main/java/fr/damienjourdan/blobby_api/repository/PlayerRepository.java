package fr.damienjourdan.blobby_api.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import fr.damienjourdan.blobby_api.model.Player;

@Repository 
public interface PlayerRepository extends JpaRepository<Player, Long> {

}

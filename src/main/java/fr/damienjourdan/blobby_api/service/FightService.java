package fr.damienjourdan.blobby_api.service;

import fr.damienjourdan.blobby_api.model.MonsterInstance;
import fr.damienjourdan.blobby_api.model.Player;
import fr.damienjourdan.blobby_api.repository.PlayerRepository;

import org.springframework.stereotype.Service;

@Service
public class FightService {

    private final PlayerRepository playerRepository;

    public FightService(PlayerRepository playerRepository) {
        this.playerRepository = playerRepository;
    }

    public void fight(Player player, MonsterInstance monster) {
        // Player FOR -> puissance du coup
        // Player DEX -> probalité de rater ou réussir
        
        // Monster level
        // Monster currentHp

        if (canFight(player)) {
            
        }

        /*
            retour
                degat infligé au monstre
                degat reçu du monstre
                
        
        */
    }

    private boolean canFight(Player player) {
        return player.getCurrentEndurance() > 0;
    }

}
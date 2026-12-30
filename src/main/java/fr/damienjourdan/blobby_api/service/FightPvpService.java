package fr.damienjourdan.blobby_api.service;

import fr.damienjourdan.blobby_api.model.Player;
import fr.damienjourdan.blobby_api.repository.PlayerRepository;
import fr.damienjourdan.blobby_api.util.CombatMath;
import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class FightPvpService {
    private final PlayerRepository playerRepository;

    public CombatMath.ExchangeOutcome fight(Player player, Player opponent) {
        
        CombatMath.ExchangeOutcome outcome = CombatMath.resolvePvpExchange(
            player.getStrength(),
            player.getDexterity(),
            player.getEndurance(),
            player.getCurrentEndurance(),
            opponent.getStrength(),
            opponent.getDexterity(),
            opponent.getEndurance(),
            opponent.getCurrentEndurance()
        );

        opponent.setCurrentEndurance(0);
        playerRepository.save(player);
        playerRepository.save(opponent);

        return outcome;
    }
}
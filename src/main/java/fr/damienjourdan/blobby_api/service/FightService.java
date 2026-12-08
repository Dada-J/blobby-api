package fr.damienjourdan.blobby_api.service;

import fr.damienjourdan.blobby_api.model.MonsterInstance;
import fr.damienjourdan.blobby_api.model.Player;
import fr.damienjourdan.blobby_api.model.Position;
import fr.damienjourdan.blobby_api.repository.MonsterInstanceRepository;
import fr.damienjourdan.blobby_api.repository.PlayerRepository;
import fr.damienjourdan.blobby_api.util.CombatMath;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

import org.springframework.stereotype.Service;

@Service
public class FightService {

    private final PlayerRepository playerRepository;
    private final MonsterInstanceRepository monsterInstanceRepository;
    private final PositionService positionService;
    private final PlayerProgressionService playerProgressionService;

    public FightService(
        PlayerRepository playerRepository, 
        MonsterInstanceRepository monsterInstanceRepository,
        PositionService positionService,
        PlayerProgressionService playerProgressionService
    ) {
        this.playerRepository = playerRepository;
        this.monsterInstanceRepository = monsterInstanceRepository;
        this.positionService = positionService;
        this.playerProgressionService = playerProgressionService;
    }

    public CombatMath.ExchangeOutcome fight(Player player, MonsterInstance monster) {
        // Exemple : plus le niveau du monstre est élevé, plus chaque point de dégât rapporte d'XP
        double xpPerDamage = 0.5 + (monster.getLevel() * 0.1);


        CombatMath.ExchangeOutcome outcome = CombatMath.resolveExchange(
            player.getStrength(),
            player.getDexterity(),
            player.getEndurance(),
            player.getCurrentEndurance(),
            monster.getCurrentEndurance(),
            monster.getLevel(),
            10,
            xpPerDamage
        );

        if (outcome.monsterDefeated() == true) {
            List<Position> list = positionService.findAvailiablePositions(monster.getWorld());
            int randomIndex = ThreadLocalRandom.current().nextInt(list.size());
            int newLevel = ThreadLocalRandom.current().nextInt(
                monster.getMonster().getMinLevel(), 
                monster.getMonster().getMaxLevel() + 1
            );
            monster.setPosition(list.get(randomIndex));
            monster.setLevel(newLevel);
            monster.setCurrentEndurance(monster.getMonster().getEndurance());
        } else {
            monster.setCurrentEndurance(outcome.remainingMonsterHp());
            player.setCurrentEndurance(outcome.remainingPlayerHp());
        }

        playerProgressionService.grantXp(player, outcome.xpGained());

        monsterInstanceRepository.save(monster);

        return outcome;
    }
}
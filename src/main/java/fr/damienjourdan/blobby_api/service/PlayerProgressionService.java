package fr.damienjourdan.blobby_api.service;

import fr.damienjourdan.blobby_api.model.Player;
import fr.damienjourdan.blobby_api.repository.PlayerRepository;
import fr.damienjourdan.blobby_api.util.LevelCurve;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PlayerProgressionService {

    private static final int STAT_POINTS_PER_LEVEL = 10;

    private final PlayerRepository playerRepository;

    public PlayerProgressionService(PlayerRepository playerRepository) {
        this.playerRepository = playerRepository;
    }

    @Transactional
    public void grantXp(Long playerId, int gainedXp) {
        Player player = playerRepository.findById(playerId)
                .orElseThrow(() -> new IllegalArgumentException("Player not found: " + playerId));

        if (gainedXp <= 0 || player.getLevel() >= LevelCurve.maxLevel()) {
            return;
        }

        int xp = player.getCurrentLevelExperience() + gainedXp;
        int level = player.getLevel();
        int levelsGained = 0;

        while (level < LevelCurve.maxLevel()) {
            int needed = LevelCurve.xpRequiredForNextLevel(level);
            if (xp < needed) {
                break;
            }
            xp -= needed;
            level++;
            levelsGained++;
            applyLevelUpRewards(player);
        }

        // Au niveau max, on borne l'XP courante à 0 (ou on garde l'état propre)
        if (level >= LevelCurve.maxLevel()) {
            xp = 0;
        }

        player.setLevel(level);
        player.setCurrentLevelExperience(xp);

        playerRepository.save(player);
    }

    private void applyLevelUpRewards(Player player) {
        // 1. Points de statistiques à distribuer (force, endurance, dextérité)
        player.setAvailableStatPoints(player.getAvailableStatPoints() + STAT_POINTS_PER_LEVEL);
    }
}
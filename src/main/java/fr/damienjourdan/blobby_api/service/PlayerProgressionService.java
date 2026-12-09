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

    public record ExperienceProgression(
        boolean hasLevelUp,
        int levelUpCount,
        int level,
        int currentLevelExperience,
        int maxCurrentLevelExperience,
        int statPointsGained,
        int availableStatPoints
    ) {}

    public PlayerProgressionService(PlayerRepository playerRepository) {
        this.playerRepository = playerRepository;
    }

    @Transactional
    public ExperienceProgression grantExperience(Player player, int gainedXp) {
        if (gainedXp <= 0 || player.getLevel() >= LevelCurve.maxLevel()) {
            return new ExperienceProgression(
                false, 
                0, 
                player.getLevel(), 
                player.getCurrentLevelExperience(),
                LevelCurve.xpRequiredForNextLevel(player.getLevel()),
                0,
                player.getAvailableStatPoints()
            );
        }

        int xp = player.getCurrentLevelExperience() + gainedXp;
        int level = player.getLevel();
        int levelsGained = 0;
        int statPointsGained = 0;

        while (level < LevelCurve.maxLevel()) {
            int needed = LevelCurve.xpRequiredForNextLevel(level);
            if (xp < needed) {
                break;
            }
            xp -= needed;
            level++;
            levelsGained = levelsGained + 1;
            statPointsGained = statPointsGained + STAT_POINTS_PER_LEVEL;
        }

        // Au niveau max, on borne l'XP courante à 0 (ou on garde l'état propre)
        if (level >= LevelCurve.maxLevel()) {
            xp = 0;
        }

        player.setLevel(level);
        player.setCurrentLevelExperience(xp);
        player.setAvailableStatPoints(player.getAvailableStatPoints() + statPointsGained);

        Player playerSaved = playerRepository.save(player);

        return new ExperienceProgression(
            levelsGained > 0, 
            levelsGained, 
            playerSaved.getLevel(), 
            playerSaved.getCurrentLevelExperience(),
            LevelCurve.xpRequiredForNextLevel(playerSaved.getLevel()),
            statPointsGained,
            playerSaved.getAvailableStatPoints()
        );
    }
}
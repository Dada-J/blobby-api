package fr.damienjourdan.blobby_api.service;

import org.springframework.stereotype.Service;

import fr.damienjourdan.blobby_api.dto.PlayerSpecDto;
import fr.damienjourdan.blobby_api.model.Player;
import fr.damienjourdan.blobby_api.repository.PlayerRepository;
import fr.damienjourdan.blobby_api.util.LevelCurve;

@Service 
public class PlayerService {
    private final PlayerRepository playerRepository;

    public PlayerService(PlayerRepository playerRepository) {
        this.playerRepository = playerRepository;
    }

    public PlayerSpecDto findSpec(Long playerId) {
        Player player = playerRepository.findById(playerId).orElseThrow();

        return PlayerSpecDto.builder()
            .name(player.getName())
            .level(player.getLevel())
            .currentLevelExperience(player.getCurrentLevelExperience())
            .maxCurrentLevelExperience(LevelCurve.xpRequiredForNextLevel(player.getLevel()))
            .currentEndurance(player.getCurrentEndurance())
            .endurance(player.getEndurance())
            .currentMana(player.getCurrentMana())
            .strength(player.getStrength())
            .dexterity(player.getDexterity())
            .madness(player.getMadness())
            .availableStatPoints(player.getAvailableStatPoints())
            .build();
    }
}

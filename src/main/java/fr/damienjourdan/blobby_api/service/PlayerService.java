package fr.damienjourdan.blobby_api.service;

import java.util.List;

import org.springframework.stereotype.Service;

import fr.damienjourdan.blobby_api.dto.PlayerDto;
import fr.damienjourdan.blobby_api.model.Item;
import fr.damienjourdan.blobby_api.model.Player;
import fr.damienjourdan.blobby_api.repository.PlayerRepository;
import fr.damienjourdan.blobby_api.util.LevelCurve;

@Service 
public class PlayerService {
    private final PlayerRepository playerRepository;

    public PlayerService(PlayerRepository playerRepository) {
        this.playerRepository = playerRepository;
    }

    public PlayerDto.PlayerSpec findSpec(Long playerId) {
        Player player = playerRepository.findById(playerId).orElseThrow();

        return PlayerDto.PlayerSpec.builder()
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

    public PlayerDto.PlayerWallet findWallet(Long playerId) {
        Player player = playerRepository.findById(playerId).orElseThrow();

        List<PlayerDto.PlayerWallet.WalletEntryDto> itemDtos = player.getItems().stream()
            .map(entry -> {
                Item item = entry.getItem();
                return new PlayerDto.PlayerWallet.WalletEntryDto(
                        item.getId(),
                        item.getName(),
                        item.getWalletCategory(),
                        entry.getQuantity(),
                        item.getMaxStackable()
                );
            })
            .toList();

        return new PlayerDto.PlayerWallet(
                itemDtos
        );
    }

    public PlayerDto.PlayerSpec updateSpec(Long playerId, PlayerDto.StatAllocation input) {
        int totalRequested = input.totalPoints();

        if (totalRequested <= 0) {
            throw new IllegalArgumentException("At least one stat point must be allocated");
        }

        Player player = playerRepository.findById(playerId).orElseThrow();

        int available = player.getAvailableStatPoints();
        if (totalRequested > available) {
            throw new IllegalArgumentException(
                "Requested %d stat points, but only %d available".formatted(totalRequested, available)
            );
        }

        player.setStrength(player.getStrength() + input.strengthAdded());
        player.setDexterity(player.getDexterity() + input.dexterityAdded());
        player.setEndurance(player.getEndurance() + input.enduranceAdded());
        player.setAvailableStatPoints(available - totalRequested);

        // Si l'endurance augmente les PV max, recalculer ici côté serveur
        Player saved = playerRepository.save(player);

        return PlayerDto.PlayerSpec.builder()
            .name(saved.getName())
            .level(saved.getLevel())
            .currentLevelExperience(saved.getCurrentLevelExperience())
            .maxCurrentLevelExperience(LevelCurve.xpRequiredForNextLevel(saved.getLevel()))
            .currentEndurance(saved.getCurrentEndurance())
            .endurance(saved.getEndurance())
            .currentMana(saved.getCurrentMana())
            .strength(saved.getStrength())
            .dexterity(saved.getDexterity())
            .madness(saved.getMadness())
            .availableStatPoints(saved.getAvailableStatPoints())
            .build();
    }
}

package fr.damienjourdan.blobby_api.service;

import java.util.UUID;

import org.springframework.stereotype.Service;

import fr.damienjourdan.blobby_api.dto.WorldDto;
import fr.damienjourdan.blobby_api.mapper.WorldMapper;
import fr.damienjourdan.blobby_api.model.Player;
import fr.damienjourdan.blobby_api.model.World;
import fr.damienjourdan.blobby_api.repository.PlayerRepository;
import fr.damienjourdan.blobby_api.repository.WorldRepository;

@Service 
public class WorldService {
    private final WorldRepository worldRepository;
    private final PlayerRepository playerRepository;
    private final WorldMapper worldMapper;

    public WorldService(WorldRepository worldRepository, WorldMapper worldMapper, PlayerRepository playerRepository) {
        this.worldRepository = worldRepository;
        this.worldMapper = worldMapper;
        this.playerRepository = playerRepository;
    }

    public WorldDto.GetOutput findWorld(UUID playerId) {
        Player player = playerRepository.findById(playerId).orElseThrow();
        World world = this.worldRepository.findById(player.getWorld().getId())
                .orElseThrow(() -> new RuntimeException("Monde introuvable !"));

        return worldMapper.toGetOutputDto(world, player.getId());
    }
}

package fr.damienjourdan.blobby_api.service;

import org.springframework.stereotype.Service;

import fr.damienjourdan.blobby_api.dto.WorldDto;
import fr.damienjourdan.blobby_api.mapper.WorldMapper;
import fr.damienjourdan.blobby_api.model.World;
import fr.damienjourdan.blobby_api.repository.WorldRepository;

@Service 
public class WorldService {
    private final WorldRepository worldRepository;
    private final WorldMapper worldMapper;

    public WorldService(WorldRepository worldRepository, WorldMapper worldMapper) {
        this.worldRepository = worldRepository;
        this.worldMapper = worldMapper;
    }

    public WorldDto.GetOutput findWorld(Long id) {
        World world = this.worldRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Monde introuvable !"));

        return worldMapper.toGetOutputDto(world);
    }
}

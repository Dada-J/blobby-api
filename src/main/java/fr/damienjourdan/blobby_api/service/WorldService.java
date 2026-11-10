package fr.damienjourdan.blobby_api.service;

import org.springframework.stereotype.Service;

import fr.damienjourdan.blobby_api.model.World;
import fr.damienjourdan.blobby_api.repository.WorldRepository;

@Service 
public class WorldService {
    private final WorldRepository worldRepository;

    public WorldService(WorldRepository worldRepository) {
        this.worldRepository = worldRepository;
    }

    public World findWorld() {
        return this.worldRepository.findById(1L)
                .orElseThrow(() -> new RuntimeException("Monde introuvable !"));
    }
}

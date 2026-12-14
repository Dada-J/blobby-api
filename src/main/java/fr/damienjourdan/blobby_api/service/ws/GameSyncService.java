package fr.damienjourdan.blobby_api.service.ws;

import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import fr.damienjourdan.blobby_api.dto.WorldDto;
import fr.damienjourdan.blobby_api.mapper.WorldMapper;
import fr.damienjourdan.blobby_api.model.World;

@Service
public class GameSyncService {

    private final SimpMessagingTemplate messagingTemplate;
    private final WorldMapper worldMapper;

    public GameSyncService(SimpMessagingTemplate messagingTemplate, WorldMapper worldMapper) {
        this.messagingTemplate = messagingTemplate;
        this.worldMapper = worldMapper;
    }

    public void broadcastWorldState(World world) {
        WorldDto.GetOutput state = worldMapper.toGetOutputDto(world, null);

        // 3. Envoyer sur le canal WebSocket du monde
        messagingTemplate.convertAndSend("/topic/world/" + world.getId(), state);
    }
}

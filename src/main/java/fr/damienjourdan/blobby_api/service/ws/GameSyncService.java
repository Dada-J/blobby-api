package fr.damienjourdan.blobby_api.service.ws;

import java.util.UUID;

import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import fr.damienjourdan.blobby_api.dto.PlayerHpEvent;
import fr.damienjourdan.blobby_api.dto.WorldDto;
import fr.damienjourdan.blobby_api.mapper.WorldMapper;
import fr.damienjourdan.blobby_api.model.World;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class GameSyncService {
    private final SimpMessagingTemplate messagingTemplate;
    private final WorldMapper worldMapper;

    public void broadcastWorldState(World world) {
        WorldDto.GetOutput state = worldMapper.toGetOutputDto(world, null);

        // 3. Envoyer sur le canal WebSocket du monde
        messagingTemplate.convertAndSend("/topic/world/" + world.getId(), state);
    }

    public void notifyHpChanged(UUID targetUserId, PlayerHpEvent event) {
        messagingTemplate.convertAndSendToUser(
            targetUserId.toString(),
            "/queue/hp",
            event
        );
    }
}

package fr.damienjourdan.blobby_api.service.ws;

import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import fr.damienjourdan.blobby_api.dto.WorldItemDto;
import fr.damienjourdan.blobby_api.dto.WorldMonsterDto;
import fr.damienjourdan.blobby_api.dto.WorldPlayerDto;
import fr.damienjourdan.blobby_api.dto.ws.WorldStateResponseDto;
import fr.damienjourdan.blobby_api.model.World;

@Service
public class GameSyncService {

    private final SimpMessagingTemplate messagingTemplate;

    public GameSyncService(SimpMessagingTemplate messagingTemplate) {
        this.messagingTemplate = messagingTemplate;
    }

    public void broadcastWorldState(World world) {
        // 2. Mapper vers le DTO allégé
        WorldStateResponseDto state = WorldStateResponseDto.builder()
            .players(world.getPlayers().stream().map(p -> WorldPlayerDto.builder()
                    .id(p.getId())
                    .name(p.getName())
                    .position(p.getPosition())
                    .isCurrentPlayer(false)
                    .build()
                ).toList()
            )
            .monsters(world.getMonsters().stream().map(m -> WorldMonsterDto.builder()
                    .currentEndurance(m.getCurrentEndurance())
                    .name(m.getMonster().getName())
                    .position(m.getPosition())
                    .level(m.getLevel())
                    .build()
                ).toList()
            )
            .items(world.getItems().stream().map(i -> WorldItemDto.builder()
                    .position(i.getPosition())
                    .spriteKey(i.getItem().getSpriteKey())
                    .build()
                ).toList()
            )
            .build();

        // 3. Envoyer sur le canal WebSocket du monde
        messagingTemplate.convertAndSend("/topic/world/" + world.getId(), state);
    }
}

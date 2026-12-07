package fr.damienjourdan.blobby_api.service.ws;

import java.util.List;

import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import fr.damienjourdan.blobby_api.dto.WorldMonsterDto;
import fr.damienjourdan.blobby_api.dto.WorldPlayerDto;
import fr.damienjourdan.blobby_api.dto.ws.WorldStateResponseDto;
import fr.damienjourdan.blobby_api.model.MonsterInstance;
import fr.damienjourdan.blobby_api.model.Player;
import fr.damienjourdan.blobby_api.repository.MonsterInstanceRepository;
import fr.damienjourdan.blobby_api.repository.PlayerRepository;

@Service
public class GameSyncService {

    private final SimpMessagingTemplate messagingTemplate;
    private final PlayerRepository playerRepository;
    private final MonsterInstanceRepository monsterRepository;

    public GameSyncService(SimpMessagingTemplate messagingTemplate, PlayerRepository playerRepository, MonsterInstanceRepository monsterRepository) {
        this.messagingTemplate = messagingTemplate;
        this.playerRepository = playerRepository;
        this.monsterRepository = monsterRepository;
    }

    public void broadcastWorldState(Player player) {
        // 1. Récupérer toutes les entités du monde
        // (Adaptez selon vos méthodes de repository)
        List<Player> players = playerRepository.findByWorld(player.getWorld()); 
        List<MonsterInstance> monsters = monsterRepository.findByWorld(player.getWorld());

        // 2. Mapper vers le DTO allégé
        WorldStateResponseDto state = WorldStateResponseDto.builder()
            .players(players.stream().map(p -> WorldPlayerDto.builder()
                    .id(p.getId())
                    .name(p.getName())
                    .position(p.getPosition())
                    .isCurrentPlayer(false)
                    .build()
                ).toList()
            )
            .monsters(monsters.stream().map(m -> WorldMonsterDto.builder()
                    .currentEndurance(m.getCurrentEndurance())
                    .name(m.getMonster().getName())
                    .position(m.getPosition())
                    .level(m.getLevel())
                    .build()
                ).toList())
            .build();

        // 3. Envoyer sur le canal WebSocket du monde
        messagingTemplate.convertAndSend("/topic/world/" + player.getWorld().getId(), state);
    }
}

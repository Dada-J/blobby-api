package fr.damienjourdan.blobby_api.service.collision_handler;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

import org.springframework.stereotype.Component;

import fr.damienjourdan.blobby_api.dto.MoveDto;
import fr.damienjourdan.blobby_api.dto.MoveDto.PostOutput.FightDescriptionDto;
import fr.damienjourdan.blobby_api.model.MonsterInstance;
import fr.damienjourdan.blobby_api.model.Player;
import fr.damienjourdan.blobby_api.model.Position;
import fr.damienjourdan.blobby_api.model.World;
import fr.damienjourdan.blobby_api.repository.MonsterInstanceRepository;
import fr.damienjourdan.blobby_api.service.CollisionType;
import fr.damienjourdan.blobby_api.service.ICollisionHandler;
import fr.damienjourdan.blobby_api.service.PositionService;
import fr.damienjourdan.blobby_api.service.ws.GameSyncService;

@Component 
public class FightPveHandler implements ICollisionHandler {

    private final MonsterInstanceRepository monsterInstanceRepository;
    private final PositionService positionService;
    private final GameSyncService gameSyncService;

    public FightPveHandler(MonsterInstanceRepository monsterInstanceRepository, PositionService positionService, GameSyncService gameSyncService) {
        this.monsterInstanceRepository = monsterInstanceRepository;
        this.positionService = positionService;
        this.gameSyncService = gameSyncService;
    }

    @Override
    public CollisionType getSupportedType() { return CollisionType.FIGHT_PVE; }

    @Override
    public MoveDto.PostOutput handle(Player player, int targetX, int targetY, World world) {

        //trouver le monstre & le déplacer

        MonsterInstance currentMonster = monsterInstanceRepository.findByWorldAndPositionXAndPositionY(world, targetX, targetY).orElseThrow();

        // Verify if status permit fight
        // Fight Player vs Monster
        // Send xp point to player is success fight
        // Move monster if kiled
        // Update player status
        // Send fight notification

        List<Position> list = positionService.findAvailiablePositions(world);
        int randomIndex = ThreadLocalRandom.current().nextInt(list.size());

        currentMonster.setPosition(list.get(randomIndex));
        monsterInstanceRepository.save(currentMonster);

        gameSyncService.broadcastWorldState(player);

        return MoveDto.PostOutput.builder()
                .message("Monstre devant toi")
                .type(CollisionType.FIGHT_PVE)
                .fightDescription(FightDescriptionDto.builder()
                    .damageReceived(0)
                    .damageDealt(0)
                    .remainingHp(100)
                    .opponentRemainingHp(0)
                    .build()
                )
                .build();
    }
}

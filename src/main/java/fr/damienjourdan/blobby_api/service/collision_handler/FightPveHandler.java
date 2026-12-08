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
import fr.damienjourdan.blobby_api.service.FightService;
import fr.damienjourdan.blobby_api.service.ICollisionHandler;
import fr.damienjourdan.blobby_api.service.PositionService;
import fr.damienjourdan.blobby_api.service.ws.GameSyncService;
import fr.damienjourdan.blobby_api.util.CombatMath;

@Component 
public class FightPveHandler implements ICollisionHandler {

    private final MonsterInstanceRepository monsterInstanceRepository;
    private final PositionService positionService;
    private final GameSyncService gameSyncService;
    private final FightService fightService;

    public FightPveHandler(
        MonsterInstanceRepository monsterInstanceRepository, 
        PositionService positionService, 
        GameSyncService gameSyncService,
        FightService fightService
    ) {
        this.monsterInstanceRepository = monsterInstanceRepository;
        this.positionService = positionService;
        this.gameSyncService = gameSyncService;
        this.fightService = fightService;
    }

    @Override
    public CollisionType getSupportedType() { return CollisionType.FIGHT_PVE; }

    @Override
    public MoveDto.PostOutput handle(Player player, int targetX, int targetY, World world) {

        //trouver le monstre & le déplacer

        MonsterInstance currentMonster = monsterInstanceRepository.findByWorldAndPositionXAndPositionY(world, targetX, targetY).orElseThrow();

        CombatMath.ExchangeOutcome fightResult = fightService.fight(player, currentMonster);

        gameSyncService.broadcastWorldState(player);

        return MoveDto.PostOutput.builder()
                .message("Monstre devant toi")
                .type(CollisionType.FIGHT_PVE)
                .fightDescription(FightDescriptionDto.builder()
                    .damageReceived(fightResult.damageTaken())
                    .damageDealt(fightResult.damageDealt())
                    .remainingHp(fightResult.remainingPlayerHp())
                    .opponentRemainingHp(fightResult.remainingMonsterHp())
                    .build()
                )
                .build();
    }
}

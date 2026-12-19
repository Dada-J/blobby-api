package fr.damienjourdan.blobby_api.service.collision_handler;

import org.springframework.stereotype.Component;

import fr.damienjourdan.blobby_api.dto.MoveOutputDto;
import fr.damienjourdan.blobby_api.model.MonsterInstance;
import fr.damienjourdan.blobby_api.model.Player;
import fr.damienjourdan.blobby_api.model.World;
import fr.damienjourdan.blobby_api.repository.MonsterInstanceRepository;
import fr.damienjourdan.blobby_api.service.CollisionType;
import fr.damienjourdan.blobby_api.service.FightService;
import fr.damienjourdan.blobby_api.service.ICollisionHandler;
import fr.damienjourdan.blobby_api.service.PlayerProgressionService;
import fr.damienjourdan.blobby_api.service.PlayerService;
import fr.damienjourdan.blobby_api.service.PlayerProgressionService.ExperienceProgression;
import fr.damienjourdan.blobby_api.service.ws.GameSyncService;
import fr.damienjourdan.blobby_api.util.CombatMath;
import lombok.RequiredArgsConstructor;

@Component 
@RequiredArgsConstructor
public class FightPveHandler implements ICollisionHandler {

    private final MonsterInstanceRepository monsterInstanceRepository;
    private final GameSyncService gameSyncService;
    private final FightService fightService;
    private final PlayerProgressionService playerProgressionService;
    private final PlayerService playerService;

    @Override
    public CollisionType getSupportedType() { return CollisionType.FIGHT_PVE; }

    @Override
    public Integer getManaCost() { return 3; }

    @Override
    public MoveOutputDto handle(Player player, int targetX, int targetY, World world) {
        double remainingMana = player.getCurrentMana() - this.getManaCost();

        if (
            player.getCurrentEndurance() <= 0 || 
            remainingMana <= 0
        ) {
            return new MoveOutputDto.SimpleMove(
                player.getPosition().getX(),
                player.getPosition().getY(),
                playerService.findSpec(player.getId()),
                playerService.findWallet(player.getId())
            );
        }

        player.setCurrentMana(remainingMana);

        MonsterInstance currentMonster = monsterInstanceRepository.findByWorldAndPositionXAndPositionY(world, targetX, targetY).orElseThrow();

        CombatMath.ExchangeOutcome fightResult = fightService.fight(player, currentMonster);

        ExperienceProgression progress = playerProgressionService.grantExperience(player, fightResult.experienceGained());

        gameSyncService.broadcastWorldState(world);

        return new MoveOutputDto.CombatTriggered(
            player.getPosition().getX(),
            player.getPosition().getY(),
            fightResult.damageDealt(),
            fightResult.damageReceived(),
            fightResult.experienceGained(),
            progress.hasLevelUp(),
            progress.levelUpCount(),
            progress.statPointsGained(),
            playerService.findSpec(player.getId()),
            playerService.findWallet(player.getId())
        );
    }
}

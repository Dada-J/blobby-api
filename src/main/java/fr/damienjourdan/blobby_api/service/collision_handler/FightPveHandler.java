package fr.damienjourdan.blobby_api.service.collision_handler;

import org.springframework.stereotype.Component;

import fr.damienjourdan.blobby_api.dto.MoveOutputDto;
import fr.damienjourdan.blobby_api.model.Monster;
import fr.damienjourdan.blobby_api.model.MonsterInstance;
import fr.damienjourdan.blobby_api.model.Player;
import fr.damienjourdan.blobby_api.model.World;
import fr.damienjourdan.blobby_api.model.type.Gender;
import fr.damienjourdan.blobby_api.repository.MonsterInstanceRepository;
import fr.damienjourdan.blobby_api.service.CollisionType;
import fr.damienjourdan.blobby_api.service.FightPveService;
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
    private final FightPveService fightPveService;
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
            remainingMana < 0
        ) {
            return new MoveOutputDto.SimpleMove(
                player.getPosition().getX(),
                player.getPosition().getY(),
                playerService.findSpec(player.getId()),
                playerService.findWallet(player.getId()),
                "Tu ne disposes pas d'assez de mana pour te battre"
            );
        }

        player.setCurrentMana(remainingMana);

        MonsterInstance currentMonster = monsterInstanceRepository.findByWorldAndPositionXAndPositionY(world, targetX, targetY).orElseThrow();

        CombatMath.ExchangeOutcome fightResult = fightPveService.fight(player, currentMonster);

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
            playerService.findWallet(player.getId()),
            this.messageBuilder(fightResult, progress, currentMonster, player)
        );
    }

    private String messageBuilder(
        CombatMath.ExchangeOutcome fightResult,
        ExperienceProgression progress,
        MonsterInstance monsterI,
        Player player
    ) {
        Monster monster =  monsterI.getMonster(); 

        String monsterOf = "du " + monster.getName();
        String monsterThe = "Le " + monster.getName();

        if (Gender.FEMALE == monster.getGender()) {
            monsterOf = "de la " + monster.getName();
            monsterThe = "La " + monster.getName();
        }

        String playerAttack = "d'une belle mandale";
        String message = "Tu te fends %s dans la gueule à l'intention %s...\n".formatted(playerAttack, monsterOf);

        if (true == fightResult.playerHit()) {
            if (true == fightResult.playerCritical()) {
                message += "Le coup est porté avec brio... ";
            }

            message += "%s est touché de plein fouet et perd %s PdV(s)...".formatted(monsterThe, fightResult.damageDealt());
        } else {
            message += "Mais tu te rates lamentablement...";
        }

        if (false == fightResult.monsterDefeated()) {
            message += "\n\n";
            message += "%s riposte par %s ".formatted(monsterThe, monster.getAttack());

            if (false == fightResult.playerDodged()) {
                message += "et te touche, tu perds %sPdV(s) ".formatted(fightResult.damageReceived());
                if (true == fightResult.playerDefeated()) {
                    message += "te faisant passer au statut de larve immonde...";
                }
            } else {
                message += " mais il te rate lamentablement...";
            }
        } else {
            message += "\n %s s'écroule et prend la fuite...".formatted(monsterThe);
        }

        if (true == fightResult.playerHit()) {
            message += "\n\n";
            message += "Tu gagnes %s xps et %s point(s) de folie...".formatted(fightResult.experienceGained(), 0);

            if (true == progress.hasLevelUp()) {
                message += "accédant par là même au niveau %s !!!".formatted(progress.level());
            }
        }

        return message;
    }
}

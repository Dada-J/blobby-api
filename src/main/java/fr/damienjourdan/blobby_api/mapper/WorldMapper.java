package fr.damienjourdan.blobby_api.mapper;

import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.stereotype.Component;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import fr.damienjourdan.blobby_api.configuration.CustomProperties;
import fr.damienjourdan.blobby_api.dto.WorldMonsterDto;
import fr.damienjourdan.blobby_api.dto.WorldPlayerDto;
import fr.damienjourdan.blobby_api.dto.WorldTeleporterDto;
import fr.damienjourdan.blobby_api.dto.WorldDto;
import fr.damienjourdan.blobby_api.dto.WorldItemDto;
import fr.damienjourdan.blobby_api.model.World;
import fr.damienjourdan.blobby_api.service.PlayerSkinResolver;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j 
@Component 
@RequiredArgsConstructor
public class WorldMapper {
    private final PlayerSkinResolver playerSkinResolver;
    private final CustomProperties props;

    public WorldDto.GetOutput toGetOutputDto(World world, UUID playerId) {
		String baseUrl = ServletUriComponentsBuilder.fromCurrentContextPath().toUriString();
		String basePath = baseUrl + "/" + props.blobbyApi().worldDir() + "/" + world.getName() + "/";

        var monsterDtos = world.getMonsters().stream().map(m -> {
                return WorldMonsterDto.builder()
                    .currentEndurance(m.getCurrentEndurance())
                    .name(m.getMonster().getName())
                    .position(m.getPosition())
                    .level(m.getLevel())
                    .build();
            }
        ).collect(Collectors.toList());

        var playerDtos = world.getPlayers().stream().map(p -> {
                return WorldPlayerDto.builder()
                    .id(p.getId())
                    .name(p.getName())
                    .position(p.getPosition())
                    .spriteKeyMe(playerSkinResolver.resolveSkin(p.getCurrentEndurance() > 0, true, p.getGender()))
                    .spriteKeyOther(playerSkinResolver.resolveSkin(p.getCurrentEndurance() > 0, false, p.getGender()))
                    .build();
            }
        ).collect(Collectors.toList());

        var teleporterDtos = world.getTeleporters().stream().map(t -> {
                return WorldTeleporterDto.builder()
                    .id(t.getId())
                    .position(t.getPosition())
                    .build();
            }
        ).collect(Collectors.toList());

        var itemDtos = world.getItems().stream().map(i -> {
                return WorldItemDto.builder()
                    .id(i.getId())
                    .name(i.getItem().getName())
                    .position(i.getPosition())
                    .spriteKey(i.getItem().getSpriteKey())
                    .build();
            }
        ).collect(Collectors.toList());

        return WorldDto.GetOutput.builder()
                .worldId(world.getId())
                .worldName(world.getName())
                .worldBasePath(basePath)
                .worldFileName(basePath + world.getFileName())
                .monsters(monsterDtos)
                .players(playerDtos)
                .teleporters(teleporterDtos)
                .items(itemDtos)
                .build();
    }
}

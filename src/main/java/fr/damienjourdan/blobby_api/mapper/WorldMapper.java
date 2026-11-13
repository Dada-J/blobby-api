package fr.damienjourdan.blobby_api.mapper;

import java.util.stream.Collectors;

import org.springframework.stereotype.Component;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import fr.damienjourdan.blobby_api.configuration.CustomProperties;
import fr.damienjourdan.blobby_api.dto.WorldDto;
import fr.damienjourdan.blobby_api.model.World;
import lombok.extern.slf4j.Slf4j;

@Slf4j 
@Component 
public class WorldMapper {
    private CustomProperties props;

    public WorldMapper(CustomProperties props) {
        this.props = props;
    }

    public WorldDto.GetOutput toGetOutputDto(World world) {
		String baseUrl = ServletUriComponentsBuilder.fromCurrentContextPath().toUriString();
		String basePath = baseUrl + "/" + props.getWorldDir() + "/" + world.getName() + "/";

        var monsterDtos = world.getMonsters().stream().map(m -> {
                log.info("{}", m);

                return WorldDto.GetOutput.MonsterDto.builder()
                    .currentHp(m.getCurrentHp())
                    .name(m.getMonster().getName())
                    .position(m.getPosition())
                    .build();
            }
        ).collect(Collectors.toList());

        var playerDtos = world.getPlayers().stream().map(p -> {
                log.info("{}", p);

                return WorldDto.GetOutput.PlayerDto.builder()
                    .name(p.getName())
                    .position(p.getPosition())
                    .isCurrentPlayer(p.getName().equals("WorldOfBoom"))
                    .build();
            }
        ).collect(Collectors.toList());

        return WorldDto.GetOutput.builder()
                .worldName(world.getName())
                .worldBasePath(basePath)
                .worldFileName(basePath + world.getFileName())
                .monsters(monsterDtos)
                .players(playerDtos)
                .build();
    }
}

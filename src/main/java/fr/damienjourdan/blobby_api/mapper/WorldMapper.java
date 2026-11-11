package fr.damienjourdan.blobby_api.mapper;

import org.springframework.stereotype.Component;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import fr.damienjourdan.blobby_api.configuration.CustomProperties;
import fr.damienjourdan.blobby_api.dto.WorldDTO;
import fr.damienjourdan.blobby_api.model.World;

@Component 
public class WorldMapper {
    private CustomProperties props;

    public WorldMapper(CustomProperties props) {
        this.props = props;
    }

    public WorldDTO.GetOutput toGetOutputDto(World world) {
		String baseUrl = ServletUriComponentsBuilder.fromCurrentContextPath().toUriString();
		String basePath = baseUrl + "/" + props.getWorldDir() + "/" + world.getName() + "/";

        return WorldDTO.GetOutput.builder()
                .worldName(world.getName())
                .worldBasePath(basePath)
                .worldFileName(basePath + world.getFileName())
                .build();
    }
}

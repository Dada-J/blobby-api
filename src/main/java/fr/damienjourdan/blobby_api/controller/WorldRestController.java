package fr.damienjourdan.blobby_api.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import fr.damienjourdan.blobby_api.dto.WorldDTO;
import fr.damienjourdan.blobby_api.model.World;
import fr.damienjourdan.blobby_api.service.WorldService;
import lombok.extern.slf4j.Slf4j;

@Slf4j 
@RestController 
@RequestMapping ("/world")
public class WorldRestController {

	private final WorldService worldService;

	public WorldRestController(WorldService worldService) {
		this.worldService = worldService;
	}

	@GetMapping
	public WorldDTO.GetOutput get() 
	{
		World world = this.worldService.findWorld();

		String baseUrl = ServletUriComponentsBuilder.fromCurrentContextPath().toUriString();
		String fullDomainPath = baseUrl + "/worlds/" + "world1" + "/" + world.getFileName();

		return WorldDTO.GetOutput.builder()
					.worldName(world.getName())
					.worldFileName(fullDomainPath)
					.build();
	}
}

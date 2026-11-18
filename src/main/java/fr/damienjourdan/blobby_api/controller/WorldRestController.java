package fr.damienjourdan.blobby_api.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import fr.damienjourdan.blobby_api.dto.WorldDto;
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
	public WorldDto.GetOutput get(@RequestHeader("X-Player-Id") Long playerId) 
	{
		return this.worldService.findWorld(playerId);
	}
}

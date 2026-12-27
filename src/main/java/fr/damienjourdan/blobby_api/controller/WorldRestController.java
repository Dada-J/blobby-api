package fr.damienjourdan.blobby_api.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import fr.damienjourdan.blobby_api.dto.WorldDto;
import fr.damienjourdan.blobby_api.security.CurrentUserProvider;
import fr.damienjourdan.blobby_api.service.WorldService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j 
@RestController 
@RequestMapping ("/world")
@RequiredArgsConstructor
public class WorldRestController {
	private final WorldService worldService;
	private final CurrentUserProvider currentUserProvider;

	@GetMapping
	public WorldDto.GetOutput get() 
	{
		return this.worldService.findWorld(currentUserProvider.currentUserId());
	}
}

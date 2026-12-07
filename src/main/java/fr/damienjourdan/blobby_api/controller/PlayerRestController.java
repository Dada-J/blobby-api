package fr.damienjourdan.blobby_api.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import fr.damienjourdan.blobby_api.dto.PlayerSpecDto;
import fr.damienjourdan.blobby_api.service.PlayerService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;

@Slf4j 
@RestController 
@RequestMapping ("/player")
public class PlayerRestController {

	private final PlayerService playerService;

	public PlayerRestController(PlayerService playerService) {
		this.playerService = playerService;
	}

	@GetMapping
	public PlayerSpecDto get(@AuthenticationPrincipal Jwt jwt) {
		return playerService.findSpec(jwt.getClaim("userId"));
	}
}

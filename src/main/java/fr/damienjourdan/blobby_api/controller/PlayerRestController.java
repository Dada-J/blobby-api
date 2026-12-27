package fr.damienjourdan.blobby_api.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import fr.damienjourdan.blobby_api.dto.PlayerDto;
import fr.damienjourdan.blobby_api.security.CurrentUserProvider;
import fr.damienjourdan.blobby_api.service.PlayerService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;

@Slf4j 
@RestController 
@RequestMapping ("/player")
@RequiredArgsConstructor
public class PlayerRestController {
	private final PlayerService playerService;
	private final CurrentUserProvider currentUserProvider;

	@GetMapping
	public PlayerDto.PlayerSpec get() {
		return playerService.findSpec(currentUserProvider.currentUserId());
	}

	@PutMapping 
	public PlayerDto.PlayerSpec put(@Valid @RequestBody PlayerDto.StatAllocation input) {
		return playerService.updateSpec(currentUserProvider.currentUserId(), input);
	}
}

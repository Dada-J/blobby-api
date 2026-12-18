package fr.damienjourdan.blobby_api.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import fr.damienjourdan.blobby_api.dto.PlayerDto;
import fr.damienjourdan.blobby_api.service.PlayerService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;

@Slf4j 
@RestController 
@RequestMapping ("/wallet")
@RequiredArgsConstructor
public class PlayerWalletRestController {

	private final PlayerService playerService;

	@GetMapping
	public PlayerDto.PlayerWallet get(@AuthenticationPrincipal Jwt jwt) {
		return playerService.findWallet(jwt.getClaim("userId"));
	}
}

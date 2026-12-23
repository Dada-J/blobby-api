package fr.damienjourdan.blobby_api.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import fr.damienjourdan.blobby_api.dto.PlayerDto;
import fr.damienjourdan.blobby_api.service.PlayerService;
import fr.damienjourdan.blobby_api.service.item.ItemService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;


@Slf4j 
@RestController 
@RequestMapping ("/wallet")
@RequiredArgsConstructor
public class PlayerWalletRestController {
	private final PlayerService playerService;
	private final ItemService itemService;

	@GetMapping
	public PlayerDto.PlayerWallet get(@AuthenticationPrincipal Jwt jwt) {
		return playerService.findWallet(jwt.getClaim("userId"));
	}

	@PutMapping("/item/use")
	public Boolean putItemUse(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody Long playerWalletLineId) {
		return itemService.useItemWallet(jwt.getClaim("userId"), playerWalletLineId);
	}

	@DeleteMapping("/item/delete/{id}")
	public Boolean delteItemUse(@AuthenticationPrincipal Jwt jwt, @Valid @PathVariable Long id) {
		return itemService.deleteItemWallet(jwt.getClaim("userId"), id);
	}
}

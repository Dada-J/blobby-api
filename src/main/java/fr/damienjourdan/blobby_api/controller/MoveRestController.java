package fr.damienjourdan.blobby_api.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import fr.damienjourdan.blobby_api.dto.MoveInputDto;
import fr.damienjourdan.blobby_api.dto.MoveOutputDto;
import fr.damienjourdan.blobby_api.service.MoveDispatcherService;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;


@Slf4j 
@RestController 
@RequestMapping ("/move")
public class MoveRestController {

	private final MoveDispatcherService moveDispatcherService;

	public MoveRestController(MoveDispatcherService moveDispatcherService) {
		this.moveDispatcherService = moveDispatcherService;
	}

	@PostMapping
	public MoveOutputDto post(
		@Valid @RequestBody MoveInputDto input,
		@AuthenticationPrincipal Jwt jwt
	) {
		return moveDispatcherService.processPlayerMove(jwt.getClaim("userId"), input.getX(), input.getY());
	}
}

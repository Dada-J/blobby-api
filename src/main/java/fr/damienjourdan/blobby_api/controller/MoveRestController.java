package fr.damienjourdan.blobby_api.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import fr.damienjourdan.blobby_api.dto.MoveDto;
import fr.damienjourdan.blobby_api.service.MoveDispatcherService;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;

import java.security.Principal;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;


@Slf4j 
@RestController 
@RequestMapping ("/move")
public class MoveRestController {

	private final MoveDispatcherService moveDispatcherService;

	public MoveRestController(MoveDispatcherService moveDispatcherService) {
		this.moveDispatcherService = moveDispatcherService;
	}

	@PostMapping
	public MoveDto.PostOutput post(
		@RequestHeader ("X-Player-Id") Long playerId, 
		@Valid @RequestBody MoveDto.PostInput input,
		@AuthenticationPrincipal Jwt jwt
	) {
		String username = jwt.getSubject();
		log.info("id: " + jwt.getClaim("userId") + " user: " + username);

		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

		if (authentication != null && authentication.isAuthenticated()) {
            String currentUsername = authentication.getName();
			log.info(currentUsername);
        }

		return moveDispatcherService.processPlayerMove(playerId, input.getX(), input.getY());
	}
}

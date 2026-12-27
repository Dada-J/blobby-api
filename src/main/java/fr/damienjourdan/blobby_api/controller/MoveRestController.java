package fr.damienjourdan.blobby_api.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import fr.damienjourdan.blobby_api.dto.MoveInputDto;
import fr.damienjourdan.blobby_api.dto.MoveOutputDto;
import fr.damienjourdan.blobby_api.security.CurrentUserProvider;
import fr.damienjourdan.blobby_api.service.MoveDispatcherService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;


@Slf4j 
@RestController 
@RequestMapping ("/move")
@RequiredArgsConstructor
public class MoveRestController {
	private final MoveDispatcherService moveDispatcherService;
	private final CurrentUserProvider currentUserProvider;

	@PostMapping
	public MoveOutputDto post(@Valid @RequestBody MoveInputDto input) {
		return moveDispatcherService.processPlayerMove(currentUserProvider.currentUserId(), input.getX(), input.getY());
	}
}

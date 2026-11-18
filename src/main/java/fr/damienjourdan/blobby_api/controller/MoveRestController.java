package fr.damienjourdan.blobby_api.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import fr.damienjourdan.blobby_api.dto.MoveDto;
import fr.damienjourdan.blobby_api.service.MoveDispatcherService;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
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
	public MoveDto.PostOutput post(@RequestHeader ("X-Player-Id") Long playerId, @Valid @RequestBody MoveDto.PostInput input) {
		return moveDispatcherService.processPlayerMove(playerId, input.getX(), input.getY());
	}
}

package fr.damienjourdan.blobby_api.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import fr.damienjourdan.blobby_api.dto.MoveDto;
import fr.damienjourdan.blobby_api.service.MoveService;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;


@Slf4j 
@RestController 
@RequestMapping ("/move")
public class MoveRestController {

	private final MoveService moveService;

	public MoveRestController(MoveService moveService) {
		this.moveService = moveService;
	}

	@PostMapping
	public MoveDto.PostOutput post(@Valid @RequestBody MoveDto.PostInput input) {
		return moveService.move(input.getX(), input.getY());
	}
}

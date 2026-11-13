package fr.damienjourdan.blobby_api.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;

import fr.damienjourdan.blobby_api.dto.MoveDto;
import fr.damienjourdan.blobby_api.model.Player;
import fr.damienjourdan.blobby_api.model.Position;
import fr.damienjourdan.blobby_api.model.World;
import fr.damienjourdan.blobby_api.repository.PlayerRepository;
import fr.damienjourdan.blobby_api.repository.WorldRepository;

@Service 
public class MoveService {

    private PlayerRepository playerRepository;
    private WorldRepository worldRepository;
    private CollisionService collisionService;

    public MoveService(PlayerRepository playerRepository, CollisionService collisionService, WorldRepository worldRepository) {
        this.playerRepository = playerRepository;
        this.collisionService = collisionService;
        this.worldRepository = worldRepository;
    }

    public MoveDto.PostOutput move(Integer x, Integer y) {
        Player player = playerRepository.findById(1L)
            .orElseThrow(() -> new IllegalStateException("Joueur introuvable"));

        Position currentPosition = player.getPosition();

        int[] newPosition = calculateNextStep(currentPosition.getX(), currentPosition.getY(), x, y);

        World world = worldRepository.findById(1L).orElseThrow();

        boolean hitWall = collisionService.isCollision(world.getName(), world.getFileName(), newPosition[0], newPosition[1]);

        if (hitWall) {
            return MoveDto.PostOutput.builder().x(currentPosition.getX()).y(currentPosition.getY()).build();
        }

        player.setPosition(Position.builder().x(newPosition[0]).y(newPosition[1]).build());
        playerRepository.save(player);

        return MoveDto.PostOutput.builder().x(newPosition[0]).y(newPosition[1]).build();
    }

    public static int[] calculateNextStep(int currentX, int currentY, int targetX, int targetY) {
        int nextX = currentX;
        int nextY = currentY;

        if (currentX < targetX) {
            nextX++;
        } else if (currentX > targetX) {
            nextX--;
        } 
        
        if (currentY < targetY) {
            nextY++;
        } else if (currentY > targetY) {
            nextY--;
        }

        return new int[] {nextX, nextY};
    }
}

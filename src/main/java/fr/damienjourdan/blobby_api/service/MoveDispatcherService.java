package fr.damienjourdan.blobby_api.service;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import fr.damienjourdan.blobby_api.dto.MoveOutputDto;
import fr.damienjourdan.blobby_api.model.Player;
import fr.damienjourdan.blobby_api.model.Position;
import fr.damienjourdan.blobby_api.model.World;
import fr.damienjourdan.blobby_api.repository.PlayerRepository;
import fr.damienjourdan.blobby_api.repository.WorldRepository;

@Service 
public class MoveDispatcherService {

    private final PlayerRepository playerRepository;
    private final WorldRepository worldRepository;
    private final CollisionService collisionService;
    private final Map<CollisionType, ICollisionHandler> handlersMap;

    public MoveDispatcherService(
        PlayerRepository playerRepository, 
        CollisionService collisionService, 
        WorldRepository worldRepository,
        List<ICollisionHandler> handlers
    ) {
        this.playerRepository = playerRepository;
        this.collisionService = collisionService;
        this.worldRepository = worldRepository;
        this.handlersMap = handlers.stream().collect(Collectors.toMap(h -> h.getSupportedType(), h -> h));
    }

    public MoveOutputDto processPlayerMove(UUID playerId, Integer targetX, Integer targetY) {
        Player player = playerRepository.findById(playerId)
            .orElseThrow(() -> new IllegalStateException("Joueur introuvable"));
        World world = worldRepository.findById(player.getWorld().getId()).orElseThrow();

        Position currentPosition = player.getPosition();
        int[] newPosition = calculateNextStep(currentPosition.getX(), currentPosition.getY(), targetX, targetY);

        CollisionType collisionType = collisionService.detect(player, newPosition[0], newPosition[1]);
        ICollisionHandler handler = handlersMap.get(collisionType);

        if (handler == null) {
            throw new IllegalStateException("Aucun gestionnaire trouvé pour le type : " + collisionType);
        }

        return handler.handle(player, newPosition[0], newPosition[1], world);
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

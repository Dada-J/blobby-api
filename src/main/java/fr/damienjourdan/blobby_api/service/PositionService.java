package fr.damienjourdan.blobby_api.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;

import fr.damienjourdan.blobby_api.model.MonsterInstance;
import fr.damienjourdan.blobby_api.model.Player;
import fr.damienjourdan.blobby_api.model.Position;
import fr.damienjourdan.blobby_api.model.World;
import fr.damienjourdan.blobby_api.repository.MonsterInstanceRepository;
import fr.damienjourdan.blobby_api.repository.PlayerRepository;

@Service 
public class PositionService {

    private final CollisionService collisionService;
    private final MonsterInstanceRepository monsterInstanceRepository;
    private final PlayerRepository playerRepository;

    public PositionService(CollisionService collisionService, MonsterInstanceRepository monsterInstanceRepository, PlayerRepository playerRepository) {
        this.collisionService = collisionService;
        this.monsterInstanceRepository = monsterInstanceRepository;
        this.playerRepository = playerRepository;
    }

    public List<Position> findAvailiablePositions(World world) {
        boolean[][] cells = collisionService.loadAndParseCollisionGrid(world.getName(), world.getFileName());
        List<MonsterInstance> monsters = monsterInstanceRepository.findByWorld(world);
        List<Player> players = playerRepository.findByWorld(world);

        int maxX = cells.length;
        int maxY = cells[0].length;

        // 3. Marquer les positions des monstres à true
        for (MonsterInstance monster : monsters) {
            if (monster.getPosition() != null) {
                int x = monster.getPosition().getX();
                int y = monster.getPosition().getY();

                // Sécurité pour s'assurer que les coordonnées sont dans la grille
                if (x >= 0 && x < maxX && y >= 0 && y < maxY) {
                    cells[x][y] = true; // Case occupée par un monstre
                }
            }
        }

        // 4. Marquer les positions des joueurs à true
        for (Player player : players) {
            if (player.getPosition() != null) {
                int x = player.getPosition().getX();
                int y = player.getPosition().getY();

                if (x >= 0 && x < maxX && y >= 0 && y < maxY) {
                    cells[x][y] = true; // Case occupée par un joueur
                }
            }
        }

        List<Position> freePositions = new ArrayList<>();

        for (int x = 0; x < cells.length; x++) {
            for (int y = 0; y < cells[x].length; y++) {
                if (!cells[x][y]) { // Si la case est libre (false)
                    freePositions.add(new Position(x, y));
                }
            }
        }

        return freePositions;
    }
}

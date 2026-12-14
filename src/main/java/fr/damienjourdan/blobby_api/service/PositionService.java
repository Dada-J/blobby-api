package fr.damienjourdan.blobby_api.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;

import fr.damienjourdan.blobby_api.model.ItemInstance;
import fr.damienjourdan.blobby_api.model.MonsterInstance;
import fr.damienjourdan.blobby_api.model.Player;
import fr.damienjourdan.blobby_api.model.Position;
import fr.damienjourdan.blobby_api.model.Teleporter;
import fr.damienjourdan.blobby_api.model.World;
import fr.damienjourdan.blobby_api.repository.ItemInstanceRepository;
import fr.damienjourdan.blobby_api.repository.MonsterInstanceRepository;
import fr.damienjourdan.blobby_api.repository.PlayerRepository;
import fr.damienjourdan.blobby_api.repository.TeleporterRepository;

@Service 
public class PositionService {

    private final CollisionService collisionService;
    private final MonsterInstanceRepository monsterInstanceRepository;
    private final PlayerRepository playerRepository;
    private final TeleporterRepository teleporterRepository;
    private final ItemInstanceRepository itemInstanceRepository;

    public PositionService(
        CollisionService collisionService, 
        MonsterInstanceRepository monsterInstanceRepository, 
        PlayerRepository playerRepository,
        TeleporterRepository teleporterRepository,
        ItemInstanceRepository itemInstanceRepository
    ) {
        this.collisionService = collisionService;
        this.monsterInstanceRepository = monsterInstanceRepository;
        this.playerRepository = playerRepository;
        this.teleporterRepository = teleporterRepository;
        this.itemInstanceRepository = itemInstanceRepository;
    }

    public List<Position> findAvailiablePositions(World world) {
        boolean[][] cells = collisionService.loadAndParseCollisionGrid(world.getName(), world.getFileName());
        List<MonsterInstance> monsters = monsterInstanceRepository.findByWorld(world);
        List<Player> players = playerRepository.findByWorld(world);
        List<Teleporter> teleporters = teleporterRepository.findByWorldSource(world);
        List<ItemInstance> items = itemInstanceRepository.findByWorld(world);

        int maxX = cells[0].length;
        int maxY = cells.length;

        // 3. Marquer les positions des monstres à true
        for (MonsterInstance monster : monsters) {
            if (monster.getPosition() != null) {
                int x = monster.getPosition().getX();
                int y = monster.getPosition().getY();

                // Sécurité pour s'assurer que les coordonnées sont dans la grille
                if (x >= 0 && x < maxX && y >= 0 && y < maxY) {
                    cells[y][x] = true; // Case occupée par un monstre
                }
            }
        }

        // 4. Marquer les positions des joueurs à true
        for (Player player : players) {
            if (player.getPosition() != null) {
                int x = player.getPosition().getX();
                int y = player.getPosition().getY();

                if (x >= 0 && x < maxX && y >= 0 && y < maxY) {
                    cells[y][x] = true; // Case occupée par un joueur
                }
            }
        }

        // 5. Marquer les positions des teleporters
        for (Teleporter teleporter : teleporters) {
            if (teleporter.getPosition() != null) {
                int x = teleporter.getPosition().getX();
                int y = teleporter.getPosition().getY();

                if (x >= 0 && x < maxX && y >= 0 && y < maxY) {
                    cells[y][x] = true; // Case occupée par un teleporteur
                }
            }
        }

        // 6. Marquer les positions des items
        for (ItemInstance item : items) {
            if (item.getPosition() != null) {
                int x = item.getPosition().getX();
                int y = item.getPosition().getY();

                if (x >= 0 && x < maxX && y >= 0 && y < maxY) {
                    cells[y][x] = true; // Case occupée par un teleporteur
                }
            }
        }

        List<Position> freePositions = new ArrayList<>();

        for (int y = 0; y < maxY; y++) {
            for (int x = 0; x < maxX; x++) {
                if (!cells[y][x]) { // Si la case est libre (false)
                    freePositions.add(new Position(x, y));
                }
            }
        }

        return freePositions;
    }
}

package fr.damienjourdan.blobby_api.service;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.Function;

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

        markOccupiedCells(cells, monsters, monster -> monster.getPosition());
        markOccupiedCells(cells, players, player -> player.getPosition());
        markOccupiedCells(cells, teleporters, teleporter -> teleporter.getPosition());
        markOccupiedCells(cells, items, item -> item.getPosition());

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

    public Position findRandomAvailiablePosition(World world) {
        List<Position> list = this.findAvailiablePositions(world);
        int randomIndex = ThreadLocalRandom.current().nextInt(list.size());
        
        return list.get(randomIndex);
    }

    private <T> void markOccupiedCells(
        boolean[][] cells,
        Collection<T> entities,
        Function<T, Position> positionExtractor
    ) {
        if (cells == null || cells.length == 0 || entities == null || entities.isEmpty()) {
            return;
        }
        
        int maxX = cells[0].length;
        int maxY = cells.length;

        for (T entity : entities) {
            if (entity == null) {
                continue;
            }
            Position pos = positionExtractor.apply(entity);
            if (pos == null) {
                continue;
            }
            int x = pos.getX();
            int y = pos.getY();

            if (x >= 0 && x < maxX && y >= 0 && y < maxY) {
                cells[y][x] = true;
            }
        }
    }
}

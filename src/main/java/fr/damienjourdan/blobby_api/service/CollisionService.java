package fr.damienjourdan.blobby_api.service;

import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.stereotype.Service;

import fr.damienjourdan.blobby_api.configuration.CustomProperties;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.io.InputStream;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class CollisionService {

    private final ResourceLoader resourceLoader;
    private final ObjectMapper objectMapper;
    private CustomProperties props;

    private final ConcurrentHashMap<String, boolean[][]> gridCache = new ConcurrentHashMap<>();

    public CollisionService(ResourceLoader resourceLoader, ObjectMapper objectMapper, CustomProperties props) {
        this.resourceLoader = resourceLoader;
        this.objectMapper = objectMapper;
        this.props = props;
    }

    /**
     * Vérifie si la position (tileX, tileY) est en collision.
     * Si la map n'est pas encore en cache, elle est chargée et parsée une seule fois.
     */
    public boolean isCollision(String folderKey, String fileName, int tileX, int tileY) {
        String cacheKey = folderKey + "/" + fileName;

        // Récupère la grille depuis le cache, ou la charge si elle n'y est pas encore
        boolean[][] grid = gridCache.computeIfAbsent(cacheKey, key -> loadAndParseCollisionGrid(folderKey, fileName));

        // 1. Vérification des limites de la map
        if (tileY < 0 || tileX < 0 || tileY >= grid.length || tileX >= grid[0].length) {
            return true; // Hors limites = considéré comme un mur
        }

        // 2. Accès direct en mémoire (Ultra rapide !)
        return grid[tileY][tileX];
    }

    /**
     * Charge le fichier JSON une seule fois et transforme le layer "Collision" en tableau 2D.
     */
    private boolean[][] loadAndParseCollisionGrid(String folderKey, String fileName) {
        System.out.println("[CACHE] Chargement et mise en cache de la map : " + folderKey + "/" + fileName);
        
        try {
            String location = "classpath:static/" + props.getWorldDir() + "/" + folderKey + "/" + fileName;
            Resource resource = resourceLoader.getResource(location);

            if (!resource.exists()) {
                throw new RuntimeException("Fichier de map introuvable : " + location);
            }

            try (InputStream inputStream = resource.getInputStream()) {
                JsonNode rootNode = objectMapper.readTree(inputStream);
                JsonNode layers = rootNode.get("layers");

                for (JsonNode layer : layers) {
                    if ("Collision".equals(layer.path("name").asString())) {
                        int width = layer.get("width").asInt();
                        int height = layer.get("height").asInt();
                        JsonNode dataArray = layer.get("data");

                        // Création du tableau 2D [hauteur][largeur]
                        boolean[][] grid = new boolean[height][width];

                        for (int y = 0; y < height; y++) {
                            for (int x = 0; x < width; x++) {
                                int index = y * width + x;
                                int tileId = dataArray.get(index).asInt();
                                // true si tileId > 0 (il y a un obstacle), false sinon
                                grid[y][x] = (tileId > 0);
                            }
                        }
                        return grid;
                    }
                }
            }
        } catch (Exception e) {
            throw new RuntimeException("Erreur lors du parsing du fichier de collision de la map", e);
        }

        // Par défaut, si aucun calque "Collision" n'est trouvé
        return new boolean[1][1];
    }

    /**
     * Optionnel : Permet de vider le cache si vous modifiez la map pendant que le serveur tourne.
     */
    public void evictCache(String folderKey, String fileName) {
        gridCache.remove(folderKey + "/" + fileName);
    }
}
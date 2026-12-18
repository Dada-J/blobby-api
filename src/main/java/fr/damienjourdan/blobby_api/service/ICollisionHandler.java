package fr.damienjourdan.blobby_api.service;

import fr.damienjourdan.blobby_api.dto.MoveOutputDto;
import fr.damienjourdan.blobby_api.model.Player;
import fr.damienjourdan.blobby_api.model.World;

public interface ICollisionHandler {
    // Indique quel type de collision ce gestionnaire prend en charge
    CollisionType getSupportedType();

    // Exécute la logique métier spécifique et renvoie la réponse pour Angular/Phaser
    MoveOutputDto handle(Player player, int targetX, int targetY, World world);

    Integer getManaCost();
}

package fr.damienjourdan.blobby_api.service;

public enum CollisionType {
    NOTHING,    // Rien -> Déplacement OK
    WALL,       // Mur -> Refusé
    PLAYER,     // Autre joueur -> Combat
    MONSTER,    // Monstre -> Combat
    ITEM,       // Objet -> Ramasser + Déplacement
    TELEPORTER  // Téléporteur -> Proposition TP
}

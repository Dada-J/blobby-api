package fr.damienjourdan.blobby_api.service;

public enum CollisionType {
    MOVE,               // Déplacement
    WALL,               // Mur -> Refusé
    FIGHT_PVE,          // Combat pve
    FIGHT_PVP,          // Combat pvp
    PICK_UP_ITEM,       // Objet -> Ramasser + Déplacement
    //TELEPORTER        // Téléporteur -> Proposition TP
}

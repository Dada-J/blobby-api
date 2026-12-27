package fr.damienjourdan.blobby_api.security;

import java.util.UUID;

import fr.damienjourdan.blobby_api.model.Player;

public interface CurrentUserProvider {
    UUID currentUserId();
    Player currentUser();
}

package fr.damienjourdan.blobby_api.service;

import org.springframework.stereotype.Component;

import fr.damienjourdan.blobby_api.model.type.Gender;

@Component
public class PlayerSkinResolver {

    public String resolveSkin(boolean alive, boolean isMe, Gender gender) {
        if (!isMe) {
            return alive ? "alive-other.gif" : "dead-other.gif";
        }

        Gender safeGender = (gender != null) ? gender : Gender.MALE;

        if (alive) {
            return switch (safeGender) {
                case MALE -> "alive-me-male.gif";
                case FEMALE -> "alive-me-female.gif";
            };
        }

        return switch (safeGender) {
            case MALE -> "dead-me-male.gif";
            case FEMALE -> "dead-me-female.gif";
        };
    }
}
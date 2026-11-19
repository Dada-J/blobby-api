package fr.damienjourdan.blobby_api.service;

import java.util.Collections;

import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import fr.damienjourdan.blobby_api.repository.PlayerRepository;
import fr.damienjourdan.blobby_api.security.SecurityUser;

@Service 
public class UserDetailsServiceImpl implements UserDetailsService {

    private final PlayerRepository playerRepository;

    public UserDetailsServiceImpl(PlayerRepository playerRepository) {
        this.playerRepository = playerRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        // Remplacez par la méthode de recherche de votre PlayerRepository (ex: findByName ou findByEmail)
        var player = playerRepository.findByName(username)
                .orElseThrow(() -> new UsernameNotFoundException("Joueur introuvable : " + username));

        // Retourne un objet UserDetails exploitable par Spring Security
        return new SecurityUser(
                player.getId(),
                player.getName(),
                player.getPassword(),
                Collections.singletonList(new SimpleGrantedAuthority("ROLE_USER"))
        );
    }
}

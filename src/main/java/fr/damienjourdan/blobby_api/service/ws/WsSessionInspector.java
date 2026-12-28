package fr.damienjourdan.blobby_api.service.ws;

import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.messaging.simp.user.SimpUser;
import org.springframework.messaging.simp.user.SimpUserRegistry;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class WsSessionInspector {

    private final SimpUserRegistry userRegistry;

    public List<Map<String, Object>> listConnectedUsers() {
        // userRegistry.getUsers().forEach(u ->
        //     u.getSessions().forEach(s ->
        //         log.info("user={} session={} subs={}", u.getName(), s.getId(), s.getSubscriptions())
        //     )
        // );

        return userRegistry.getUsers().stream()
            .map(this::toSummary)
            .toList();
    }

    private Map<String, Object> toSummary(SimpUser user) {
        List<String> sessionIds = user.getSessions().stream()
            .map(session -> session.getId())
            .toList();

        return Map.of(
            "principalName", user.getName(), // votre UUID (sub)
            "sessionCount", sessionIds.size(),
            "sessions", sessionIds
        );
    }

    public boolean isUserConnected(String userId) {
        return userRegistry.getUser(userId) != null;
    }
}
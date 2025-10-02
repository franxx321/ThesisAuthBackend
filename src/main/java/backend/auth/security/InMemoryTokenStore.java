package backend.auth.security;

import org.springframework.stereotype.Component;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class InMemoryTokenStore {
    private final Set<String> tokens = ConcurrentHashMap.newKeySet();

    public void add(String token) { tokens.add(token); }
    public boolean contains(String token) { return tokens.contains(token); }
    public void remove(String token) { tokens.remove(token); }
}

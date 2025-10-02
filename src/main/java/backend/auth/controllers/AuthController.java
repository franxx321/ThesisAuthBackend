package backend.auth.controllers;


import backend.auth.DTOs.AuthResponse;
import backend.auth.DTOs.LoginRequest;
import backend.auth.DTOs.RegisterRequest;
import backend.auth.DTOs.UserDTO;
import backend.auth.domain.User;
import backend.auth.repositories.UserRepository;
import backend.auth.security.*;
import backend.auth.services.interfaces.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;

@RestController
@RequestMapping("api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthenticationManager authManager;
    private final UserRepository userRepository;
    private final PasswordEncoder encoder;
    private final JWTService jwtService;
    private final InMemoryTokenStore tokenStore;
    private final CurrentUserService currentUser;
    private final UserService userService;

    @PostMapping("register")
    public ResponseEntity<?> register(@RequestBody RegisterRequest req) {
        if (userRepository.findByEmail(req.getEmail()).isPresent())
            return ResponseEntity.badRequest().body("Email taken");
        User u = new User();
        u.setEmail(req.getEmail());
        u.setPassword(encoder.encode(req.getPassword()));
        u.setUsername(req.getName());
        userRepository.save(u);
        return ResponseEntity.ok("Registered");
    }

    @PostMapping("login")
    public ResponseEntity<AuthResponse> login(@RequestBody LoginRequest req) {
        Authentication auth = authManager.authenticate(
                new UsernamePasswordAuthenticationToken(req.getEmail(), req.getPassword())
        );
        if (auth.isAuthenticated()) {
            AppUserDetails principal = (AppUserDetails) auth.getPrincipal();
            String token = jwtService.generate(principal.getEmail(), principal.getId());
            User u = userRepository.findByEmail(principal.getEmail()).get();
            UserDTO userDTO = new UserDTO();
            userDTO.fromUser(u);
            tokenStore.add(token);
            return ResponseEntity.ok(new AuthResponse(token,userDTO));
        }
        return ResponseEntity.status(401).build();
    }

    @PostMapping("logout")
    public ResponseEntity<?> logout(@RequestHeader("Authorization") String header) {
        if (header != null && header.startsWith("Bearer ")) {
            tokenStore.remove(header.substring(7));
        }
        return ResponseEntity.ok().build();
    }

    @GetMapping("me")
    public ResponseEntity<UserDTO> me() {
        User user = userService.findById(currentUser.getUserId());
        UserDTO userDTO = new UserDTO();
        userDTO.fromUser(user);
        return ResponseEntity.ok(userDTO);
    }
}

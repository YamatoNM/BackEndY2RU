package md.impact.ecommerce.services;

import md.impact.ecommerce.dtos.*;
import md.impact.ecommerce.entities.RefreshToken;
import md.impact.ecommerce.entities.Role;
import md.impact.ecommerce.entities.User;
import md.impact.ecommerce.exceptions.ApiException;
import md.impact.ecommerce.repositories.RefreshTokenRepository;
import md.impact.ecommerce.repositories.UserRepository;
import md.impact.ecommerce.security.JwtService;
import md.impact.ecommerce.security.TokenHasher;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final RefreshTokenRepository refreshTokenRepository;

    public AuthService(RefreshTokenRepository refreshTokenRepository, UserRepository userRepository, PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.refreshTokenRepository = refreshTokenRepository;
    }
    private AuthResponse issue(User user, UUID familyID){
        String raw = UUID.randomUUID().toString();
        refreshTokenRepository.save(new RefreshToken(
                TokenHasher.sha256Hex(raw),
                familyID,
                user,
                LocalDateTime.now().plusDays(30L)
                ));
        return new AuthResponse(
                jwtService.generate(user),
                user.getEmail(),
                user.getRole().name()
                );
    }

    @Transactional
    public AuthResponse register(RegisterRequest req) {
        if (userRepository.existsByEmail(req.email())) {
            throw ApiException.conflict("Există deja un cont cu acest email");
        }
        User user = new User(req.email(), passwordEncoder.encode(req.password()), Role.USER);
        user = userRepository.save(user);
        return issue(user, UUID.randomUUID());
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest req) {
        User user = userRepository.findByEmail(req.email())
                .orElseThrow(() -> ApiException.unauthorized("Email sau parolă incorecte"));
        if (!passwordEncoder.matches(req.password(), user.getPasswordHash())) {
            throw ApiException.unauthorized("Email sau parolă incorecte");
        }
        return issue(user, UUID.randomUUID());
    }

    @Transactional(readOnly = true)
    public MeResponse me(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> ApiException.unauthorized("Email sau parolă incorecte"));
        return new MeResponse(user.getEmail(), user.getRole().name());
    }

    private AuthResponse toResponse(User user) {
        return new AuthResponse(jwtService.generate(user), user.getEmail(), user.getRole().name());
    }
    @Transactional
    private void logout(RefreshRequest request){
        refreshTokenRepository
         .findByTokenHash(TokenHasher.sha256Hex(request.refreshToken()))
         .ifPresent(token ->
                 refreshTokenRepository.
                revokeFamily(token.getFamilyId()));
    }
    @Transactional(noRollbackFor = ApiException.class)
    public AuthResponse refresh(RefreshRequest request){
        RefreshToken existing = refreshTokenRepository
                .findByTokenHash(TokenHasher.
                        sha256Hex(request.refreshToken()))
                .orElseThrow(() -> ApiException.
                        unauthorized("invalid token"));

        if(existing.isRevoked()){
            refreshTokenRepository.revokeFamily(existing.getFamilyId());
            throw ApiException.unauthorized("Revoked session");

        }
        if(existing.getExpiresAt().isBefore(LocalDateTime.now())){
            throw ApiException.unauthorized("Expired session");
        }
        existing.revoke();
        return issue(existing.getUser(), existing.getFamilyId());

    }
}


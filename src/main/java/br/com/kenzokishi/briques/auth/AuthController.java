package br.com.kenzokishi.briques.auth;

import br.com.kenzokishi.briques.config.AppProperties;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
@Tag(name = "Autenticação")
public class AuthController {

    public record Login(@NotBlank String usuario, @NotBlank String senha) { }

    public record Token(String token, Instant expiraEm) { }

    private final AuthenticationManager authManager;
    private final JwtEncoder jwtEncoder;
    private final AppProperties props;

    public AuthController(AuthenticationManager authManager, JwtEncoder jwtEncoder, AppProperties props) {
        this.authManager = authManager;
        this.jwtEncoder = jwtEncoder;
        this.props = props;
    }

    @PostMapping("/login")
    @Operation(summary = "Entra com usuário e senha e recebe um token JWT")
    public Token login(@Valid @RequestBody Login login) {
        var auth = authManager.authenticate(new UsernamePasswordAuthenticationToken(login.usuario(), login.senha()));
        var agora = Instant.now();
        var expira = agora.plus(props.jwtValidadeHoras(), ChronoUnit.HOURS);
        var claims = JwtClaimsSet.builder()
                .issuer("briques-api")
                .subject(auth.getName())
                .issuedAt(agora)
                .expiresAt(expira)
                .build();
        var header = JwsHeader.with(MacAlgorithm.HS256).build();
        var token = jwtEncoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
        return new Token(token, expira);
    }
}

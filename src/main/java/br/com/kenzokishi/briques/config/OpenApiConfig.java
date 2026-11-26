package br.com.kenzokishi.briques.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(info = @Info(
        title = "Controle de briques",
        version = "1.0.0",
        description = "API do controle de revenda de peças de computador: estoque, vendas com rolo e fiado, desmonte de kits e lucro real por negócio. Entre em /auth/login e use o token no botão Authorize."))
@SecurityScheme(name = "jwt", type = SecuritySchemeType.HTTP, scheme = "bearer", bearerFormat = "JWT")
public class OpenApiConfig { }

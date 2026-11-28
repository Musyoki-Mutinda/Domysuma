package com.domysuma.website.core.config;

import com.domysuma.website.user.repository.UserRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.method.configuration.EnableGlobalMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.web.authentication.Http403ForbiddenEntryPoint;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;
import java.util.Arrays;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
@EnableGlobalMethodSecurity(securedEnabled = true, prePostEnabled = true)
public class SecurityConfig {

    private final UserRepo userRepo;
    private final com.domysuma.website.user.repository.AdminUserRepo adminUserRepo;

    @Value("${jwt.key.public}")
    private RSAPublicKey rsaPublicKey;

    @Value("${jwt.key.private}")
    private RSAPrivateKey rsaPrivateKey;

    @Bean
    public org.springframework.security.web.SecurityFilterChain filterChain(HttpSecurity http) throws Exception {

        http
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                .csrf(csrf -> csrf.disable())
                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED)
                )
                .authorizeRequests(auth -> auth
                        .antMatchers("/v3/api-docs/**", "/swagger-ui/**", "/swagger-ui.html").permitAll()
                        .antMatchers("/api/project/**").permitAll()
                        .antMatchers("/project/**").permitAll()
                        .antMatchers("/project").permitAll()
                        .antMatchers(HttpMethod.GET, "/api/design/**", "/api/app/region/**").permitAll()
                        .antMatchers("/auth/**").permitAll()
                        .antMatchers("/admin/auth/login", "/admin/auth/forgot-password", "/admin/auth/validate-token").permitAll()
                        .antMatchers("/admin/**").hasRole("ADMIN")
                        .antMatchers("/oauth2/**", "/login/oauth2/**").permitAll()
                        .antMatchers("/index.html", "/js/**", "/css/**", "/img/**", "/favicon.ico").permitAll()
                        .antMatchers(HttpMethod.GET, "/api/project-progress/**").permitAll()
                        .antMatchers(HttpMethod.GET, "/blogs").permitAll()
                        .antMatchers(HttpMethod.GET, "/blogs/**").permitAll()
                        .antMatchers(HttpMethod.POST, "/blogs").permitAll()
                        .antMatchers(HttpMethod.PUT, "/blogs/**").permitAll()
                        .antMatchers(HttpMethod.DELETE, "/blogs/**").permitAll()
                        .antMatchers("/api/upload/**").permitAll()
                        .antMatchers("/uploads/**").permitAll()
                        // ── Public: Careers/Recruitments (read-only, no auth required) ──
                        .antMatchers(HttpMethod.GET, "/api/recruitments").permitAll()
                        .antMatchers(HttpMethod.GET, "/api/recruitments/**").permitAll()
                        .anyRequest().authenticated()
                )
                .exceptionHandling(exception -> exception
                        .authenticationEntryPoint(new Http403ForbiddenEntryPoint())
                )
                .oauth2Login(oauth2 -> oauth2
                        .defaultSuccessUrl("/oauth2/success", true)
                        .failureUrl("/auth/oauth2/failure")
                )
                .oauth2ResourceServer(oauth2 -> oauth2
                        .jwt(jwt -> jwt.jwtAuthenticationConverter(jwtAuthenticationConverter()))
                );

        return http.build();
    }

    @Bean
    public JwtEncoder jwtEncoder() {
        var jwk = new com.nimbusds.jose.jwk.RSAKey.Builder(rsaPublicKey)
                .privateKey(rsaPrivateKey)
                .build();
        var jwkSet = new com.nimbusds.jose.jwk.JWKSet(jwk);
        return new NimbusJwtEncoder(new com.nimbusds.jose.jwk.source.ImmutableJWKSet<>(jwkSet));
    }

    @Bean
    public JwtDecoder jwtDecoder() {
        return NimbusJwtDecoder.withPublicKey(rsaPublicKey).build();
    }

    @Bean
    public JwtAuthenticationConverter jwtAuthenticationConverter() {
        JwtGrantedAuthoritiesConverter converter = new JwtGrantedAuthoritiesConverter();
        converter.setAuthoritiesClaimName("roles");
        converter.setAuthorityPrefix("ROLE_");

        JwtAuthenticationConverter authConverter = new JwtAuthenticationConverter();
        authConverter.setJwtGrantedAuthoritiesConverter(converter);
        return authConverter;
    }

    @Bean
    public UserDetailsService userDetailsService() {
        return new com.domysuma.website.user.service.CustomUserDetailsService(userRepo, adminUserRepo);
    }

    @Bean
    public AuthenticationManager authenticationManager(HttpSecurity http,
                                                       PasswordEncoder encoder,
                                                       UserDetailsService userDetailsService)
            throws Exception {

        AuthenticationManagerBuilder builder =
                http.getSharedObject(AuthenticationManagerBuilder.class);

        builder.userDetailsService(userDetailsService).passwordEncoder(encoder);
        return builder.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();

        configuration.setAllowedOrigins(Arrays.asList(
                "https://domysumaarchitects.co.ke",
                "https://admin.domysumaarchitects.co.ke",
                "https://domysumaarchitects.com",
                "https://system.domysumaarchitects.co.ke",
                "https://staff.domysumaarchitects.co.ke",
                "http://localhost:4200",
                "http://localhost:4300"
        ));

        configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        configuration.setAllowedHeaders(Arrays.asList("*"));
        configuration.setAllowCredentials(true);
        configuration.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }
}
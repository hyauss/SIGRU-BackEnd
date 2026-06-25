package br.mackenzie.it.smarcities.ambulancemonitor.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.header.writers.StaticHeadersWriter;

import br.mackenzie.it.smarcities.ambulancemonitor.security.JwtFilter;

@EnableMethodSecurity
@Configuration
public class SecurityConfig {

    private final JwtFilter jwtFilter;

    public SecurityConfig(JwtFilter jwtFilter) {
        this.jwtFilter = jwtFilter;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

        http
                // JWT não usa CSRF
                .csrf(csrf -> csrf.disable())

                // Stateless = sem sessão
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

                // Regras de acesso
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/auth/login").permitAll()
                        .requestMatchers("/auth/hash").permitAll()
                        .anyRequest().authenticated())
                
                // Filtro JWT antes do filtro padrão de login
                .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class)

                // headers de segurança
                .headers(headers -> headers

                // bloqueia iframe
                .frameOptions(frame -> frame.deny())

                // evita mime sniffing
                .contentTypeOptions(Customizer.withDefaults())

                // força HTTPS
                .httpStrictTransportSecurity(hsts ->
                    hsts.includeSubDomains(true)
                        .maxAgeInSeconds(31536000)
                )

                // evita cache de respostas sensíveis
                .cacheControl(Customizer.withDefaults())

                // headers extras
                .addHeaderWriter(new StaticHeadersWriter(
                        "X-Robots-Tag", "noindex, nofollow"))

                .addHeaderWriter(new StaticHeadersWriter(
                        "X-Permitted-Cross-Domain-Policies", "none"))
            );

        return http.build();
    }

    // Necessário para o processo de login
    @Bean
    public AuthenticationManager authenticationManager(
            AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    // Encoder de senha
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}

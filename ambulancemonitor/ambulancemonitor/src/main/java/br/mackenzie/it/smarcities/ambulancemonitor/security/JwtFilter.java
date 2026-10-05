package br.mackenzie.it.smarcities.ambulancemonitor.security;

import java.io.IOException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import br.mackenzie.it.smarcities.ambulancemonitor.model.Socorrista;
import br.mackenzie.it.smarcities.ambulancemonitor.model.UsuarioCRU;
import br.mackenzie.it.smarcities.ambulancemonitor.repository.SocorristaRepository;
import br.mackenzie.it.smarcities.ambulancemonitor.repository.UsuarioCRURepository;
import br.mackenzie.it.smarcities.ambulancemonitor.service.TokenService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class JwtFilter extends OncePerRequestFilter {

    @Autowired
    private TokenService tokenService;

    @Autowired
    private SocorristaRepository socorristaRepository;

    @Autowired
    private UsuarioCRURepository usuarioCRURepository;

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain)
            throws ServletException, IOException {

        String path = request.getRequestURI();

        // 🔓 Endpoints públicos
        if (path.startsWith("/auth")) {
            filterChain.doFilter(request, response);
            return;
        }

        // 🔓 WebSocket — autenticação JWT é feita no HandshakeInterceptor
        if (path.startsWith("/ws")) {
            filterChain.doFilter(request, response);
            return;
        }

        String token = recuperarToken(request);

        if (token != null) {
            String subject = tokenService.validarToken(token);

            if (subject != null &&
                    SecurityContextHolder.getContext().getAuthentication() == null) {

                // 1. Tenta autenticar como Socorrista (Mobile - subject é CPF)
                Socorrista socorrista = socorristaRepository
                        .findByCPF(subject)
                        .orElse(null);

                if (socorrista != null) {
                    UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
                            socorrista,
                            null,
                            socorrista.getAuthorities());

                    authentication.setDetails(
                            new WebAuthenticationDetailsSource()
                                    .buildDetails(request));

                    SecurityContextHolder
                            .getContext()
                            .setAuthentication(authentication);
                } else {
                    // 2. Tenta autenticar como UsuarioCRU (Web - subject é Email)
                    UsuarioCRU usuarioCRU = usuarioCRURepository
                            .findByEmail(subject)
                            .orElse(null);

                    if (usuarioCRU != null) {
                        UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
                                usuarioCRU,
                                null,
                                usuarioCRU.getAuthorities());

                        authentication.setDetails(
                                new WebAuthenticationDetailsSource()
                                        .buildDetails(request));

                        SecurityContextHolder
                                .getContext()
                                .setAuthentication(authentication);
                    }
                }
            }
        }

        filterChain.doFilter(request, response);
    }

    // =========================
    // RECUPERAR TOKEN DO HEADER
    // =========================
    private String recuperarToken(HttpServletRequest request) {

        String authHeader = request.getHeader("Authorization");

        if (authHeader == null)
            return null;

        if (!authHeader.startsWith("Bearer "))
            return null;

        return authHeader.substring(7);
    }
}

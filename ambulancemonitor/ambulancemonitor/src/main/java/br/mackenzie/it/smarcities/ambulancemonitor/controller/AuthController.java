package br.mackenzie.it.smarcities.ambulancemonitor.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.mackenzie.it.smarcities.ambulancemonitor.dto.LoginDTO;
import br.mackenzie.it.smarcities.ambulancemonitor.dto.TokenDTO;
import br.mackenzie.it.smarcities.ambulancemonitor.model.Socorrista;
import br.mackenzie.it.smarcities.ambulancemonitor.service.LoginDelayService;
import br.mackenzie.it.smarcities.ambulancemonitor.service.RateLimitService;
import br.mackenzie.it.smarcities.ambulancemonitor.service.TokenService;
import io.github.bucket4j.Bucket;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/auth")
public class AuthController {

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private TokenService tokenService;

    @Autowired
    private RateLimitService rateLimitService;

    @Autowired
    private LoginDelayService loginDelayService;

    @PostMapping("/login")
    public ResponseEntity<TokenDTO> login(
             @Valid @RequestBody LoginDTO dto, HttpServletRequest request) {

        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null) {
            ip = request.getRemoteAddr();
        }

        String key = ip + ":" + dto.CPF();

        

        Bucket ipBucket = rateLimitService.resolveIpBucket(ip);
        Bucket userBucket = rateLimitService.resolveUserBucket(dto.CPF());

        if (!ipBucket.tryConsume(1) || !userBucket.tryConsume(1)) {
            return ResponseEntity.status(429).build();
        }

        loginDelayService.applyDelay(key);

        try {

            // cria o token de autenticação com email e senha
            UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
                    dto.CPF(),
                    dto.senha());

            // Spring Security autentica
            Authentication authentication = authenticationManager.authenticate(authToken);

            // usuário autenticado (vem do UserDetailsService)
            Socorrista socorrista = (Socorrista) authentication.getPrincipal();

            loginDelayService.registerSuccess(key);

            // gera JWT
            String token = tokenService.gerarToken(socorrista);

            return ResponseEntity.ok(new TokenDTO(token));

        } catch (Exception e) {

            loginDelayService.registerFailure(key);
            throw e;
        }
    }
}

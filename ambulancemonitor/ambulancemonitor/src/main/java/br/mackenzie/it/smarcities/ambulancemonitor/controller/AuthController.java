package br.mackenzie.it.smarcities.ambulancemonitor.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.mackenzie.it.smarcities.ambulancemonitor.dto.LoginCRUDTO;
import br.mackenzie.it.smarcities.ambulancemonitor.dto.LoginDTO;
import br.mackenzie.it.smarcities.ambulancemonitor.dto.TokenDTO;
import br.mackenzie.it.smarcities.ambulancemonitor.model.Ambulance;
import br.mackenzie.it.smarcities.ambulancemonitor.model.Socorrista;
import br.mackenzie.it.smarcities.ambulancemonitor.model.UsuarioCRU;
import br.mackenzie.it.smarcities.ambulancemonitor.model.Enums.TipoUsuario;
import br.mackenzie.it.smarcities.ambulancemonitor.repository.AmbulanceRepository;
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
    @Qualifier("socorristaAuthenticationManager")
    private AuthenticationManager socorristaAuthenticationManager;

    @Autowired
    @Qualifier("cruAuthenticationManager")
    private AuthenticationManager cruAuthenticationManager;

    @Autowired
    private TokenService tokenService;

    @Autowired
    private RateLimitService rateLimitService;

    @Autowired
    private LoginDelayService loginDelayService;

    @Autowired 
    private AmbulanceRepository ambulanceRepository;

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

            Ambulance ambulance = ambulanceRepository.findByplaca(dto.placa());
                if (ambulance == null) {
                    throw new BadCredentialsException("Credenciais inválidas");
                }

            // cria o token de autenticação com email e senha
            UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
                    dto.CPF(),
                    dto.senha());

            // Spring Security autentica
            Authentication authentication = socorristaAuthenticationManager.authenticate(authToken);

            // usuário autenticado (vem do UserDetailsService)
            Socorrista socorrista = (Socorrista) authentication.getPrincipal();

            loginDelayService.registerSuccess(key);

            // gera JWT
            String token = tokenService.gerarToken(socorrista.getCPF(),socorrista.getId(), TipoUsuario.firstResponder,dto.placa());

            return ResponseEntity.ok(new TokenDTO(token));

        } catch (Exception e) {

            loginDelayService.registerFailure(key);
            throw e;
        }
    }

    @PostMapping("/loginCRU")
    public ResponseEntity<TokenDTO> loginCRU(
            @Valid @RequestBody LoginCRUDTO dto, HttpServletRequest request) {
                String ip = request.getHeader("X-Forwarded-For");
                if (ip == null) {
                    ip = request.getRemoteAddr();
                }
                String key = ip + ":" + dto.email();
                Bucket ipBucket = rateLimitService.resolveIpBucket(ip);
                Bucket userBucket = rateLimitService.resolveUserBucket(dto.email());
                if (!ipBucket.tryConsume(1) || !userBucket.tryConsume(1)) {
                    return ResponseEntity.status(429).build();
                }
                loginDelayService.applyDelay(key);
                try {
                    // cria o token de autenticação com email e senha
                    UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
                            dto.email(),
                            dto.senha());
                    // Spring Security autentica
                    Authentication authentication = cruAuthenticationManager.authenticate(authToken);
                    // usuário autenticado (vem do UserDetailsService)
                    UsuarioCRU usuario = (UsuarioCRU) authentication.getPrincipal();
                    loginDelayService.registerSuccess(key);
                    // gera JWT
                    String token = tokenService.gerarToken(usuario.getEmail(),usuario.getId(), usuario.getTipoUsuario());
                    return ResponseEntity.ok(new TokenDTO(token));
                } catch (Exception e) {
                    loginDelayService.registerFailure(key);
                    throw e;
                }
    }
}

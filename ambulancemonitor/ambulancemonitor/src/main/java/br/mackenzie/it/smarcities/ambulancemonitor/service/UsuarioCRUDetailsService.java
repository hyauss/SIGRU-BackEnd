package br.mackenzie.it.smarcities.ambulancemonitor.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import br.mackenzie.it.smarcities.ambulancemonitor.repository.UsuarioCRURepository;

@Service
public class UsuarioCRUDetailsService implements UserDetailsService {

    @Autowired
    private UsuarioCRURepository usuarioCRURepository;

    @Override
    public UserDetails loadUserByUsername(String email)
            throws UsernameNotFoundException {

        return usuarioCRURepository.findByEmail(email)
            .orElseThrow(() ->
                new UsernameNotFoundException(
                    "Usuário não encontrado com email: " + email
                )
            );
    }
}

package br.mackenzie.it.smarcities.ambulancemonitor.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import br.mackenzie.it.smarcities.ambulancemonitor.repository.SocorristaRepository;

@Service
public class SocorristaDetailsService implements UserDetailsService {

    @Autowired
    private SocorristaRepository socorristaRepository;

    @Override
    public UserDetails loadUserByUsername(String CPF)
            throws UsernameNotFoundException {

        return socorristaRepository.findByCPF(CPF)
            .orElseThrow(() ->
                new UsernameNotFoundException(
                    "Usuário não encontrado com email: " + CPF
                )
            );
    }
}

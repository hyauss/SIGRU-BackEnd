package br.mackenzie.it.smarcities.ambulancemonitor.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Profile("dev")
@RestController
@RequestMapping("/auth")
public class DebugController {

    @Autowired
    private PasswordEncoder encoder;

    @GetMapping("/hash")
    public String hash(@RequestParam String value) {
        return encoder.encode(value);
    }
}
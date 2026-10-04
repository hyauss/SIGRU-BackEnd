package br.mackenzie.it.smarcities.ambulancemonitor.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.auth0.jwt.JWT;
import com.auth0.jwt.interfaces.DecodedJWT;

import br.mackenzie.it.smarcities.ambulancemonitor.dto.OccurrenceDTO;
import br.mackenzie.it.smarcities.ambulancemonitor.model.Occurrence;
import br.mackenzie.it.smarcities.ambulancemonitor.service.OccurrenceService;
import jakarta.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("/occurrence")
public class OccurrenceController {
    

    @Autowired
    private OccurrenceService occurrenceService;

    @GetMapping("/byPlaca/{placa}")
    public ResponseEntity<Occurrence> getByPlaca(@PathVariable String placa) {
        return ResponseEntity.ok(occurrenceService.getByPlaca(placa));
    }

    @PatchMapping("/patch")
    public ResponseEntity<Occurrence> patch(
            HttpServletRequest request,
            @RequestBody  OccurrenceDTO dto) {

            String token = request.getHeader("Authorization").substring(7);
            DecodedJWT decoded = JWT.decode(token);
            String placa = decoded.getClaim("ambulancePlate").asString();

        return ResponseEntity.ok(
            occurrenceService.patch(placa, dto)
        );
}
}

package br.mackenzie.it.smarcities.ambulancemonitor.model.execoesEspecificas;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public class cpfInvalidoException extends RuntimeException {
        public cpfInvalidoException(String msg) {
            super(msg);
        }
    }
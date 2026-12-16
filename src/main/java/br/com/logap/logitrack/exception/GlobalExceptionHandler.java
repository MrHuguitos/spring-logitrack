package br.com.logap.logitrack.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.List;
import java.util.Objects;

@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(RegraNegocioException.class)
    public ResponseEntity<Map<String, Object>> handleRegraNegocio(RegraNegocioException ex) {
        String mensagem = Objects.requireNonNullElse(ex.getMessage(), "Erro de regra de negócio.");
    
        return ResponseEntity
            .status(HttpStatus.BAD_REQUEST)
            .body(Map.of("erro", mensagem));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> handleValidacao(MethodArgumentNotValidException ex) {
        Map<String, List<String>> campos = new HashMap<>();
        ex.getBindingResult().getFieldErrors().forEach(erro -> {
            String mensagem = Objects.requireNonNullElse(erro.getDefaultMessage(), "Valor inválido");
            campos.computeIfAbsent(erro.getField(), k -> new ArrayList<>()).add(mensagem);
        });

        return ResponseEntity
            .status(HttpStatus.BAD_REQUEST)
            .body(Map.of(
                "erro", "Falha na validação dos dados.",
                "campos", campos
            ));
    }
}

package com.escaque.backend.exception;

import jakarta.validation.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.util.LinkedHashMap;
import java.util.Map;

@RestControllerAdvice
public class ManejadorErrores {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail validacion(MethodArgumentNotValidException ex) {
        Map<String, String> errores = new LinkedHashMap<>();
        ex.getBindingResult().getFieldErrors()
                .forEach(e -> errores.putIfAbsent(e.getField(), e.getDefaultMessage()));
        ProblemDetail problema = crear(HttpStatus.BAD_REQUEST, "Datos no válidos", "Revisa los campos marcados");
        problema.setProperty("errores", errores);
        return problema;
    }

    @ExceptionHandler({HandlerMethodValidationException.class, ConstraintViolationException.class})
    public ProblemDetail parametros(Exception ex) {
        return crear(HttpStatus.BAD_REQUEST, "Datos no válidos", "Algún parámetro de la petición está fuera de rango");
    }

    @ExceptionHandler({HttpMessageNotReadableException.class, MethodArgumentTypeMismatchException.class})
    public ProblemDetail peticionMalFormada(Exception ex) {
        return crear(HttpStatus.BAD_REQUEST, "Petición mal formada", "El cuerpo o los parámetros no tienen el formato esperado");
    }

    @ExceptionHandler(CampoNoValidoException.class)
    public ProblemDetail campoNoValido(CampoNoValidoException ex) {
        ProblemDetail problema = crear(HttpStatus.BAD_REQUEST, "Datos no válidos", "Revisa los campos marcados");
        problema.setProperty("errores", Map.of(ex.getCampo(), ex.getMessage()));
        return problema;
    }

    @ExceptionHandler(DatoNoValidoException.class)
    public ProblemDetail datoNoValido(DatoNoValidoException ex) {
        return crear(HttpStatus.BAD_REQUEST, "Datos no válidos", ex.getMessage());
    }

    @ExceptionHandler(BadCredentialsException.class)
    public ProblemDetail credenciales(BadCredentialsException ex) {
        return crear(HttpStatus.UNAUTHORIZED, "No autorizado", ex.getMessage());
    }

    @ExceptionHandler(NoEncontradoException.class)
    public ProblemDetail noEncontrado(NoEncontradoException ex) {
        return crear(HttpStatus.NOT_FOUND, "No encontrado", ex.getMessage());
    }

    @ExceptionHandler(SinPermisoException.class)
    public ProblemDetail sinPermiso(SinPermisoException ex) {
        return crear(HttpStatus.FORBIDDEN, "Sin permiso", ex.getMessage());
    }

    @ExceptionHandler(ConflictoException.class)
    public ProblemDetail conflicto(ConflictoException ex) {
        return crear(HttpStatus.CONFLICT, "Conflicto", ex.getMessage());
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ProblemDetail integridad(DataIntegrityViolationException ex) {
        return crear(HttpStatus.CONFLICT, "Conflicto", "Los datos no cumplen las restricciones de la base de datos");
    }

    private ProblemDetail crear(HttpStatus estado, String titulo, String detalle) {
        ProblemDetail problema = ProblemDetail.forStatusAndDetail(estado, detalle);
        problema.setTitle(titulo);
        return problema;
    }
}

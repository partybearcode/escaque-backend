package com.escaque.backend.service;

import com.escaque.backend.dto.LogroDto;
import com.escaque.backend.dto.LogroRequest;
import com.escaque.backend.entity.Logro;
import com.escaque.backend.exception.ConflictoException;
import com.escaque.backend.exception.NoEncontradoException;
import com.escaque.backend.repository.LogroRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class LogroService {

    private final LogroRepository logroRepository;

    public LogroService(LogroRepository logroRepository) {
        this.logroRepository = logroRepository;
    }

    public List<LogroDto> listar() {
        return logroRepository.findAllByOrderByTipoAscUmbralAsc().stream()
                .map(l -> LogroDto.de(l, null))
                .toList();
    }

    public LogroDto obtener(Long id) {
        return LogroDto.de(buscar(id), null);
    }

    @Transactional
    public LogroDto crear(LogroRequest datos) {
        String codigo = datos.codigo().trim();
        if (logroRepository.existsByCodigo(codigo)) {
            throw new ConflictoException("Ya existe un logro con el código " + codigo);
        }
        Logro logro = new Logro(codigo, datos.nombre().trim(), datos.descripcion().trim(), datos.tipo(),
                datos.umbral(), datos.xpRecompensa());
        return LogroDto.de(logroRepository.save(logro), null);
    }

    @Transactional
    public LogroDto actualizar(Long id, LogroRequest datos) {
        Logro logro = buscar(id);
        String codigo = datos.codigo().trim();
        if (logroRepository.existsByCodigoAndIdNot(codigo, id)) {
            throw new ConflictoException("Ya existe un logro con el código " + codigo);
        }
        logro.setCodigo(codigo);
        logro.setNombre(datos.nombre().trim());
        logro.setDescripcion(datos.descripcion().trim());
        logro.setTipo(datos.tipo());
        logro.setUmbral(datos.umbral());
        logro.setXpRecompensa(datos.xpRecompensa());
        return LogroDto.de(logro, null);
    }

    @Transactional
    public void eliminar(Long id) {
        logroRepository.delete(buscar(id));
    }

    private Logro buscar(Long id) {
        return logroRepository.findById(id)
                .orElseThrow(() -> new NoEncontradoException("No existe el logro " + id));
    }
}

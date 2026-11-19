package com.escaque.backend.controller;

import com.escaque.backend.dto.TemaDto;
import com.escaque.backend.service.PuzzleService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/temas")
public class TemaController {

    private final PuzzleService puzzleService;

    public TemaController(PuzzleService puzzleService) {
        this.puzzleService = puzzleService;
    }

    @GetMapping
    public List<TemaDto> listar() {
        return puzzleService.listarTemas();
    }
}

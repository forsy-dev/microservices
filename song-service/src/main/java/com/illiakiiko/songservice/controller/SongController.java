package com.illiakiiko.songservice.controller;

import com.illiakiiko.songservice.dto.SongDto;
import com.illiakiiko.songservice.service.SongService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/songs")
public class SongController {

    private final SongService songService;

    public SongController(SongService songService) {
        this.songService = songService;
    }

    @PostMapping
    public ResponseEntity<Map<String, Long>> create(@Valid @RequestBody SongDto dto) {
        return ResponseEntity.ok(songService.create(dto));
    }

    @GetMapping("/{id}")
    public ResponseEntity<SongDto> get(@PathVariable String id) {
        return ResponseEntity.ok(songService.getById(id));
    }

    @DeleteMapping
    public ResponseEntity<Map<String, List<Long>>> delete(@RequestParam("id") String id) {
        return ResponseEntity.ok(songService.delete(id));
    }
}

package com.illiakiiko.songservice.service;

import com.illiakiiko.songservice.dto.SongDto;
import com.illiakiiko.songservice.entity.Song;
import com.illiakiiko.songservice.exception.SongAlreadyExistsException;
import com.illiakiiko.songservice.exception.SongNotFoundException;
import com.illiakiiko.songservice.mapper.SongMapper;
import com.illiakiiko.songservice.repository.SongRepository;
import com.illiakiiko.songservice.util.IdParser;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

@Service
public class SongService {

    private final SongRepository repository;
    private final SongMapper mapper;
    private final IdParser idParser;

    public SongService(SongRepository repository, SongMapper mapper, IdParser idParser) {
        this.repository = repository;
        this.mapper = mapper;
        this.idParser = idParser;
    }

    @Transactional
    public Map<String, Long> create(SongDto dto) {
        if (repository.existsById(dto.id())) {
            throw new SongAlreadyExistsException(dto.id());
        }
        Song saved = repository.save(mapper.toEntity(dto));
        return Map.of("id", saved.getId());
    }

    @Transactional(readOnly = true)
    public SongDto getById(String rawId) {
        long id = idParser.parseSingle(rawId);
        return repository.findById(id)
                .map(mapper::toDto)
                .orElseThrow(() -> new SongNotFoundException(id));
    }

    @Transactional
    public Map<String, List<Long>> delete(String csv) {
        List<Long> requested = idParser.parseCsv(csv);
        List<Long> existing = repository.findAllById(requested).stream()
                .map(Song::getId)
                .toList();
        repository.deleteAllById(existing);
        return Map.of("ids", existing);
    }
}

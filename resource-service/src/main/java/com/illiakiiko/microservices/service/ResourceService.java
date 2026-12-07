package com.illiakiiko.microservices.service;

import com.illiakiiko.microservices.client.SongServiceClient;
import com.illiakiiko.microservices.dto.ParsedMp3;
import com.illiakiiko.microservices.dto.SongMetadataDto;
import com.illiakiiko.microservices.entity.Resource;
import com.illiakiiko.microservices.exception.InvalidMp3Exception;
import com.illiakiiko.microservices.exception.InvalidRequestException;
import com.illiakiiko.microservices.exception.ResourceNotFoundException;
import com.illiakiiko.microservices.repository.ResourceRepository;
import com.illiakiiko.microservices.util.IdParser;
import com.illiakiiko.microservices.util.Mp3MetadataExtractor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

@Service
public class ResourceService {

    private static final String MP3_TYPE = "audio/mpeg";

    private final Mp3MetadataExtractor extractor;
    private final ResourceRepository repository;
    private final SongServiceClient songClient;
    private final IdParser idParser;

    public ResourceService(Mp3MetadataExtractor extractor, ResourceRepository repository, SongServiceClient songClient, IdParser idParser) {
        this.extractor = extractor;
        this.repository = repository;
        this.songClient = songClient;
        this.idParser = idParser;
    }

    @Transactional
    public Map<String, Long> upload(String contentType, byte[] data) {
        validateContentType(contentType);
        if (data == null || data.length == 0) {
            throw new InvalidMp3Exception("Invalid MP3 file: the request body is empty");
        }

        ParsedMp3 tags = extractor.extract(data);

        Resource saved = repository.save(new Resource(data));
        songClient.createSong(new SongMetadataDto(saved.getId(), tags.name(),
                tags.artist(), tags.album(), tags.duration(), tags.year()));
        return Map.of("id", saved.getId());
    }

    @Transactional(readOnly = true)
    public byte[] getById(String rawId) {
        long id = idParser.parseSingle(rawId);
        return repository.findById(id)
                .map(Resource::getData)
                .orElseThrow(() -> new ResourceNotFoundException(id));
    }

    @Transactional
    public Map<String, List<Long>> delete(String csv) {
        List<Long> requested = idParser.parseCsv(csv);
        List<Long> existing = repository.findAllById(requested).stream()
                .map(Resource::getId).toList();
        if (!existing.isEmpty()) {
            repository.deleteAllById(existing);
            songClient.deleteSongs(existing);
        }
        return Map.of("ids", existing);
    }

    private void validateContentType(String contentType) {
        boolean ok = contentType != null
                && MP3_TYPE.equalsIgnoreCase(contentType.split(";")[0].trim());
        if (!ok) {
            throw new InvalidRequestException("Invalid file format: " + contentType
                    + ". Only MP3 files are allowed");
        }
    }
}

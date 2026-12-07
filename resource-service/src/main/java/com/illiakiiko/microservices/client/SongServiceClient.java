package com.illiakiiko.microservices.client;

import com.illiakiiko.microservices.dto.SongMetadataDto;
import com.illiakiiko.microservices.exception.SongServiceException;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class SongServiceClient {

    private final RestClient restClient;

    public SongServiceClient(RestClient songServiceRestClient) {
        this.restClient = songServiceRestClient;
    }

    public void createSong(SongMetadataDto dto) {
        try {
            restClient.post().uri("/songs")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(dto)
                    .retrieve()
                    .toBodilessEntity();
        } catch (RestClientException e) {
            throw new SongServiceException("Failed to save song metadata", e);
        }
    }

    public void deleteSongs(List<Long> ids) {
        String csv = ids.stream().map(String::valueOf).collect(Collectors.joining(","));
        try {
            restClient.delete().uri("/songs?id={ids}", csv)
                    .retrieve()
                    .toBodilessEntity();
        } catch (RestClientException e) {
            throw new SongServiceException("Failed to delete song metadata", e);
        }
    }
}

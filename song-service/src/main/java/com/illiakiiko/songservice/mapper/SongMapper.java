package com.illiakiiko.songservice.mapper;

import com.illiakiiko.songservice.dto.SongDto;
import com.illiakiiko.songservice.entity.Song;
import org.springframework.stereotype.Component;

@Component
public class SongMapper {

    public Song toEntity(SongDto dto) {
        Song s = new Song();
        s.setId(dto.id());
        s.setName(dto.name());
        s.setArtist(dto.artist());
        s.setAlbum(dto.album());
        s.setDuration(dto.duration());
        s.setYear(dto.year());
        return s;
    }

    public SongDto toDto(Song s) {
        return new SongDto(s.getId(), s.getName(), s.getArtist(),
                s.getAlbum(), s.getDuration(), s.getYear());
    }
}

package com.illiakiiko.songservice.repository;

import com.illiakiiko.songservice.entity.Song;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SongRepository extends JpaRepository<Song, Long> {
}

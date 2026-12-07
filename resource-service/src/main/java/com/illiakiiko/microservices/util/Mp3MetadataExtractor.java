package com.illiakiiko.microservices.util;

import com.illiakiiko.microservices.dto.ParsedMp3;
import com.illiakiiko.microservices.exception.InvalidMp3Exception;
import org.apache.tika.Tika;
import org.apache.tika.exception.TikaException;
import org.apache.tika.io.TikaInputStream;
import org.apache.tika.metadata.Metadata;
import org.apache.tika.metadata.TikaCoreProperties;
import org.apache.tika.metadata.XMPDM;
import org.apache.tika.parser.ParseContext;
import org.apache.tika.parser.mp3.Mp3Parser;
import org.springframework.stereotype.Component;
import org.xml.sax.SAXException;
import org.xml.sax.helpers.DefaultHandler;

import java.io.IOException;

@Component
public class Mp3MetadataExtractor {

    private static final String INVALID_MP3_MESSAGE = "Invalid MP3 file";

    private final Tika tika = new Tika();

    public ParsedMp3 extract(byte[] data) {
        String detected = tika.detect(data);
        if (!"audio/mpeg".equals(detected)) {
            throw new InvalidMp3Exception(INVALID_MP3_MESSAGE);
        }

        Metadata metadata = new Metadata();
        try (TikaInputStream tis = TikaInputStream.get(data)) {
            new Mp3Parser().parse(tis, new DefaultHandler(), metadata, new ParseContext());
        } catch (IOException | SAXException | TikaException e) {
            throw new InvalidMp3Exception(INVALID_MP3_MESSAGE);
        }

        String name = metadata.get(TikaCoreProperties.TITLE);
        String artist = metadata.get(XMPDM.ARTIST);
        String album = metadata.get(XMPDM.ALBUM);
        String duration = formatDuration(metadata.get(XMPDM.DURATION));
        String year = metadata.get(XMPDM.RELEASE_DATE);

        requirePresent(name, artist, album, duration, year);

        return new ParsedMp3(name, artist, album, duration, year);
    }

    private String formatDuration(String rawSeconds) {
        if (rawSeconds == null || rawSeconds.isBlank()) {
            return null;
        }
        try {
            long total = Math.round(Double.parseDouble(rawSeconds));
            return String.format("%02d:%02d", total / 60, total % 60);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private void requirePresent(String... values) {
        for (String value : values) {
            if (value == null || value.isBlank()) {
                throw new InvalidMp3Exception(INVALID_MP3_MESSAGE);
            }
        }
    }
}

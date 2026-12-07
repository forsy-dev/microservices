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

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;

@Component
public class Mp3MetadataExtractor {

    private final Tika tika = new Tika();

    public ParsedMp3 extract(byte[] data) {
        String detected = tika.detect(data);
        if (!"audio/mpeg".equals(detected)) {
            throw new InvalidMp3Exception("Invalid MP3 file");
        }

        Metadata metadata = new Metadata();
        try (TikaInputStream tis = TikaInputStream.get(data)) {
            new Mp3Parser().parse(tis, new DefaultHandler(), metadata, new ParseContext());
        } catch (IOException | SAXException | TikaException e) {
            throw new InvalidMp3Exception("Invalid MP3 file");
        }

        return new ParsedMp3(
                metadata.get(TikaCoreProperties.TITLE),
                metadata.get(XMPDM.ARTIST),
                metadata.get(XMPDM.ALBUM),
                formatDuration(metadata.get(XMPDM.DURATION)),
                metadata.get(XMPDM.RELEASE_DATE));
    }

    private String formatDuration(String rawSeconds) {
        if (rawSeconds == null) return null;
        long total = Math.round(Double.parseDouble(rawSeconds));
        return String.format("%02d:%02d", total / 60, total % 60);
    }
}

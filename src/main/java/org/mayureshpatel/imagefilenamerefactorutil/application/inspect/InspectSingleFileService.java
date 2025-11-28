package org.mayureshpatel.imagefilenamerefactorutil.application.inspect;

import lombok.extern.slf4j.Slf4j;
import org.mayureshpatel.imagefilenamerefactorutil.domain.model.MediaFile;
import org.mayureshpatel.imagefilenamerefactorutil.domain.model.MediaFileWithMetadata;
import org.mayureshpatel.imagefilenamerefactorutil.domain.model.MediaType;
import org.mayureshpatel.imagefilenamerefactorutil.domain.model.MetadataSnapshot;
import org.mayureshpatel.imagefilenamerefactorutil.domain.port.MetadataReader;
import org.springframework.stereotype.Service;

import java.nio.file.Files;
import java.nio.file.Path;

@Service
@Slf4j
public class InspectSingleFileService {
    private final MetadataReader metadataReader;

    public InspectSingleFileService(MetadataReader metadataReader) {
        this.metadataReader = metadataReader;
    }

    public MediaFileWithMetadata inspect(Path path) {
        if (!Files.exists(path)) {
            throw new IllegalArgumentException("File does not exist: " + path.toAbsolutePath());
        }

        if (!Files.isRegularFile(path)) {
            throw new IllegalArgumentException("Path is not a regular file: " + path.toAbsolutePath());
        }

        MediaType mediaType = MediaType.fromString(path);
        if (mediaType == MediaType.UNKNOWN) {
            throw new IllegalArgumentException("Unsupported media type: " + path.toAbsolutePath());
        }

        MediaFile mediaFile = new MediaFile(path, mediaType);
        MetadataSnapshot snapshot = metadataReader.readMetadata(mediaFile);

        return new MediaFileWithMetadata(mediaFile, snapshot);
    }
}

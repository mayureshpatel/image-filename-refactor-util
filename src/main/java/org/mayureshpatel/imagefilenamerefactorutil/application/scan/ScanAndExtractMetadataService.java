package org.mayureshpatel.imagefilenamerefactorutil.application.scan;

import org.mayureshpatel.imagefilenamerefactorutil.domain.port.MediaFileScanner;
import org.mayureshpatel.imagefilenamerefactorutil.domain.port.MetadataReader;
import org.mayureshpatel.imagefilenamerefactorutil.domain.exception.MetadataReadException;
import lombok.extern.slf4j.Slf4j;
import org.mayureshpatel.imagefilenamerefactorutil.domain.model.MediaFile;
import org.mayureshpatel.imagefilenamerefactorutil.domain.model.MediaFileWithMetadata;
import org.mayureshpatel.imagefilenamerefactorutil.domain.model.MetadataSnapshot;
import org.springframework.stereotype.Service;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
public class ScanAndExtractMetadataService {

    private final MediaFileScanner scanner;
    private final MetadataReader metadataReader;

    public ScanAndExtractMetadataService(MediaFileScanner scanner, MetadataReader metadataReader) {
        this.scanner = scanner;
        this.metadataReader = metadataReader;
    }

    public List<MediaFileWithMetadata> scan(Path path, boolean recursive) {
        List<MediaFile> files = this.scanner.scan(path, recursive);
        List<MediaFileWithMetadata> result = new ArrayList<>();

        for (MediaFile file : files) {
            try {
                MetadataSnapshot metadataSnapshot = this.metadataReader.readMetadata(file);
                result.add(new MediaFileWithMetadata(file, metadataSnapshot));
            } catch (MetadataReadException e) {
                log.warn("Failed to read metadata from file {}: {}", file.getPath(), e.getMessage());
            }
        }

        return result;
    }

}

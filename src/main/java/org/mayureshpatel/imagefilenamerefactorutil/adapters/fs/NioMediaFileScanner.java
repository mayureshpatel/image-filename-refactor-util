package org.mayureshpatel.imagefilenamerefactorutil.adapters.fs;

import lombok.extern.slf4j.Slf4j;
import org.mayureshpatel.imagefilenamerefactorutil.domain.model.MediaFile;
import org.mayureshpatel.imagefilenamerefactorutil.domain.model.MediaType;
import org.mayureshpatel.imagefilenamerefactorutil.domain.port.MediaFileScanner;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Component
@Slf4j
public class NioMediaFileScanner implements MediaFileScanner {

    @Override
    public List<MediaFile> scan(Path root, boolean recursive) {
        if (!Files.exists(root)) {
            log.warn("Path {} does not exist", root);
            return List.of();
        }

        try (Stream<Path> stream = recursive ? Files.walk(root) : Files.list(root)) {
            return stream
                    .filter(Files::isRegularFile)
                    .map(path -> new MediaFile(path, MediaType.fromString(path)))
                    .filter(mediaFile -> mediaFile.getMediaType() != MediaType.UNKNOWN)
                    .collect(Collectors.toList());
        } catch (IOException e) {
            log.error("Failed to scan path {}", root, e);
            return List.of();
        }
    }
}

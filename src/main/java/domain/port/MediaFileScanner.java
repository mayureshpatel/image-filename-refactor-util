package domain.port;

import model.MediaFile;

import java.nio.file.Path;
import java.util.stream.Stream;

public interface MediaFileScanner {
    Stream<MediaFile> scan(Path root, boolean recursive);
}

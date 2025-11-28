package org.mayureshpatel.imagefilenamerefactorutil.domain.port;

import org.mayureshpatel.imagefilenamerefactorutil.domain.model.MediaFile;

import java.nio.file.Path;
import java.util.List;

public interface MediaFileScanner {
    /**
     * Scan the given path and return all image files
     *
     * @param path      the path
     * @param recursive whether the scan should recurse down
     * @return list of {@link MediaFile}
     */
    List<MediaFile> scan(Path path, boolean recursive);
}

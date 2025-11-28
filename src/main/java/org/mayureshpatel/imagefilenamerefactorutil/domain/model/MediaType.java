package org.mayureshpatel.imagefilenamerefactorutil.domain.model;

import java.nio.file.Path;

public enum MediaType {
    JPEG,
    PNG,
    HEIC,
    WEBP,
    GIF,
    UNKNOWN;

    /**
     * Gets the {@link MediaType} from the given path; extracting the extension.
     *
     * @param path the path
     * @return the media type
     */
    public static MediaType fromString(Path path) {
        String filename = path.getFileName().toString();

        if (filename.endsWith(".jpg") || filename.endsWith(".jpeg")) {
            return JPEG;
        }

        if (filename.endsWith(".png")) {
            return PNG;
        }

        if (filename.endsWith(".heic") || filename.endsWith(".heif")) {
            return HEIC;
        }

        if (filename.endsWith(".webp")) {
            return WEBP;
        }

        if (filename.endsWith(".gif")) {
            return GIF;
        }

        return UNKNOWN;
    }
}

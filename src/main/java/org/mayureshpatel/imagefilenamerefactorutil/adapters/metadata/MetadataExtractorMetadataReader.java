package org.mayureshpatel.imagefilenamerefactorutil.adapters.metadata;


import com.drew.imaging.ImageMetadataReader;
import com.drew.imaging.ImageProcessingException;
import com.drew.metadata.Directory;
import com.drew.metadata.Metadata;
import com.drew.metadata.Tag;
import com.drew.metadata.exif.ExifIFD0Directory;
import com.drew.metadata.exif.ExifSubIFDDirectory;
import com.drew.metadata.jpeg.JpegDirectory;
import com.drew.metadata.png.PngDirectory;
import com.drew.metadata.webp.WebpDirectory;
import lombok.extern.slf4j.Slf4j;
import org.mayureshpatel.imagefilenamerefactorutil.domain.exception.MetadataReadException;
import org.mayureshpatel.imagefilenamerefactorutil.domain.model.MediaFile;
import org.mayureshpatel.imagefilenamerefactorutil.domain.model.MediaType;
import org.mayureshpatel.imagefilenamerefactorutil.domain.model.MetadataSnapshot;
import org.mayureshpatel.imagefilenamerefactorutil.domain.port.MetadataReader;
import org.springframework.stereotype.Component;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.attribute.BasicFileAttributes;
import java.time.Instant;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.Map;

@Component
@Slf4j
public class MetadataExtractorMetadataReader implements MetadataReader {
    @Override
    public MetadataSnapshot readMetadata(MediaFile mediaFile) {
        File ioFile = mediaFile.getPath().toFile();

        try {
            Metadata metadata = ImageMetadataReader.readMetadata(ioFile);

            Instant takenAt = extractTakenAt(metadata);
            Instant creationTime = null;
            Instant modifiedTime = null;
            Integer width = extractWidth(metadata, mediaFile.getMediaType());
            Integer height = extractHeight(metadata, mediaFile.getMediaType());
            String cameraModel = extractCameraModel(metadata);
            Map<String, String> rawTags = extractRawTags(metadata);

            try {
                BasicFileAttributes attrs = Files.readAttributes(mediaFile.getPath(), BasicFileAttributes.class);

                if (attrs.creationTime() != null) {
                    creationTime = attrs.creationTime().toInstant();
                }
                if (attrs.lastModifiedTime() != null) {
                    modifiedTime = attrs.lastModifiedTime().toInstant();
                }
            } catch (IOException ex) {
                log.warn("Failed to read file attributes for {}: {}", mediaFile.getPath(), ex.getMessage());
            }

            return new MetadataSnapshot(
                    takenAt,
                    creationTime,
                    modifiedTime,
                    width,
                    height,
                    cameraModel,
                    rawTags
            );
        } catch (ImageProcessingException | IOException e) {
            throw new MetadataReadException("Failed to read metadata for " + mediaFile.getPath(), e);
        }
    }

    private Instant extractTakenAt(Metadata metadata) {
        ExifSubIFDDirectory exif = metadata.getFirstDirectoryOfType(ExifSubIFDDirectory.class);

        if (exif != null) {
            // Datetime original is usually 'when the photo was taken'
            // TAG_DATETIME_ORIGINAL has examples in docs/blogs using metadata-extractor
            Date date = exif.getDate(ExifSubIFDDirectory.TAG_DATETIME_ORIGINAL);

            if (date != null) {
                return date.toInstant();
            }
        }

        // Fallback to IFD0 datetime if original is missing
        ExifIFD0Directory ifd0 = metadata.getFirstDirectoryOfType(ExifIFD0Directory.class);
        if (ifd0 != null) {
            Date date = ifd0.getDate(ExifIFD0Directory.TAG_DATETIME);

            if (date != null) {
                return date.toInstant();
            }
        }

        return null;
    }

    private Integer extractWidth(Metadata metadata, MediaType mediaType) {
        // Type-specific directories where available (JPEG/PNG/WebP)
        Integer width = null;

        if (mediaType == MediaType.JPEG) {
            JpegDirectory jpegDirectory = metadata.getFirstDirectoryOfType(JpegDirectory.class);
            if (jpegDirectory != null && jpegDirectory.containsTag(JpegDirectory.TAG_IMAGE_WIDTH)) {
                width = jpegDirectory.getInteger(JpegDirectory.TAG_IMAGE_WIDTH);
            }
        } else if (mediaType == MediaType.PNG) {
            PngDirectory pngDirectory = metadata.getFirstDirectoryOfType(PngDirectory.class);
            if (pngDirectory != null && pngDirectory.containsTag(PngDirectory.TAG_IMAGE_WIDTH)) {
                width = pngDirectory.getInteger(PngDirectory.TAG_IMAGE_WIDTH);
            }
        } else if (mediaType == MediaType.WEBP) {
            WebpDirectory webpDirectory = metadata.getFirstDirectoryOfType(WebpDirectory.class);
            if (webpDirectory != null && webpDirectory.containsTag(WebpDirectory.TAG_IMAGE_WIDTH)) {
                width = webpDirectory.getInteger(WebpDirectory.TAG_IMAGE_WIDTH);
            }
        }

        // Fallback to Exif width (works for many formats)
        if (width == null) {
            ExifSubIFDDirectory exif = metadata.getFirstDirectoryOfType(ExifSubIFDDirectory.class);
            if (exif != null && exif.containsTag(ExifSubIFDDirectory.TAG_EXIF_IMAGE_WIDTH)) {
                width = exif.getInteger(ExifSubIFDDirectory.TAG_EXIF_IMAGE_WIDTH);
            }
        }

        return width;
    }

    private Integer extractHeight(Metadata metadata, MediaType mediaType) {
        Integer height = null;

        // Type-specific directories where available (JPEG/PNG/WebP)
        if (mediaType == MediaType.JPEG) {
            JpegDirectory jpegDirectory = metadata.getFirstDirectoryOfType(JpegDirectory.class);
            if (jpegDirectory != null && jpegDirectory.containsTag(JpegDirectory.TAG_IMAGE_HEIGHT)) {
                height = jpegDirectory.getInteger(JpegDirectory.TAG_IMAGE_HEIGHT);
            }
        } else if (mediaType == MediaType.PNG) {
            PngDirectory pngDirectory = metadata.getFirstDirectoryOfType(PngDirectory.class);
            if (pngDirectory != null && pngDirectory.containsTag(PngDirectory.TAG_IMAGE_HEIGHT)) {
                height = pngDirectory.getInteger(PngDirectory.TAG_IMAGE_HEIGHT);
            }
        } else if (mediaType == MediaType.WEBP) {
            WebpDirectory webpDirectory = metadata.getFirstDirectoryOfType(WebpDirectory.class);
            if (webpDirectory != null && webpDirectory.containsTag(WebpDirectory.TAG_IMAGE_HEIGHT)) {
                height = webpDirectory.getInteger(WebpDirectory.TAG_IMAGE_HEIGHT);
            }
        }

        // Fallback to Exif height (works for many formats)
        if (height == null) {
            ExifSubIFDDirectory exif = metadata.getFirstDirectoryOfType(ExifSubIFDDirectory.class);
            if (exif != null && exif.containsTag(ExifSubIFDDirectory.TAG_EXIF_IMAGE_HEIGHT)) {
                height = exif.getInteger(ExifSubIFDDirectory.TAG_EXIF_IMAGE_HEIGHT);
            }
        }

        return height;
    }

    private String extractCameraModel(Metadata metadata) {
        ExifIFD0Directory ifd0 = metadata.getFirstDirectoryOfType(ExifIFD0Directory.class);

        if (ifd0 != null && ifd0.containsTag(ExifIFD0Directory.TAG_MODEL)) {
            return ifd0.getString(ExifIFD0Directory.TAG_MODEL);
        }

        return null;
    }

    private Map<String, String> extractRawTags(Metadata metadata) {
        Map<String, String> tags = new LinkedHashMap<>();

        for (Directory directory : metadata.getDirectories()) {
            String directoryName = directory.getName();

            for (Tag tag : directory.getTags()) {
                String key = directoryName + "." + tag.getTagName();
                tags.put(key, tag.getDescription());
            }
        }

        return tags;
    }
}

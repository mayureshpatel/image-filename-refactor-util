package infrastructure.metadata;

import domain.port.MetadataReader;

public class MetadataExtractorMetadataReader implements MetadataReader {
    /**
     * Uses ImageMetadataReader.readMetadata(file) internally
     * Translates from Metadata/Directory/Tag into MetadataSnapshot
     * Handles all the try/catch for corrupt files, unsupported formats, etc.
     * Knows about image formats: JPEG, PNG, WebP, HEIC, etc
     *
     * Only place that touches the metadata-extractor API
     */
}

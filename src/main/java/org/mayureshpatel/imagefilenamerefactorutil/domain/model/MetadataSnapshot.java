package org.mayureshpatel.imagefilenamerefactorutil.domain.model;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.Collections;
import java.util.Map;

@Data
@NoArgsConstructor
public class MetadataSnapshot {
    private Instant takenAt;
    private Instant fileCreationTime;
    private Instant fileModifiedTime;
    private Integer width;
    private Integer height;
    private String cameraModel;
    private Map<String, String> rawTags;

    public MetadataSnapshot(
            Instant takenAt,
            Instant fileCreationTime,
            Instant fileModifiedTime,
            Integer width,
            Integer height,
            String cameraModel,
            Map<String, String> rawTags
    ) {
        this.takenAt = takenAt;
        this.fileCreationTime = fileCreationTime;
        this.fileModifiedTime = fileModifiedTime;
        this.width = width;
        this.height = height;
        this.cameraModel = cameraModel;
        this.rawTags = rawTags == null ? Collections.emptyMap() : Map.copyOf(rawTags);
    }

    @Override
    public String toString() {
        return "MetadataSnapshot{" +
                "takenAt=" + takenAt +
                ", fileCreationTime=" + fileCreationTime +
                ", fileModifiedTime=" + fileModifiedTime +
                ", width=" + width +
                ", height=" + height +
                ", cameraModel='" + cameraModel + '\'' +
                ", rawTagsSize=" + rawTags.size() +
                '}';
    }
}

package org.mayureshpatel.imagefilenamerefactorutil.model;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.Collections;
import java.util.Map;
import java.util.Optional;

@Data
@NoArgsConstructor
public class MetadataSnapshot {
    private Instant takenAt;
    private Integer width;
    private Integer height;
    private String cameraModel;
    private Map<String, String> rawTags;

    public MetadataSnapshot(
            Instant takenAt,
            Integer width,
            Integer height,
            String cameraModel,
            Map<String, String> rawTags
    ) {
        this.takenAt = takenAt;
        this.width = width;
        this.height = height;
        this.cameraModel = cameraModel;
        this.rawTags = rawTags == null ? Collections.emptyMap() : Map.copyOf(rawTags);
    }
}

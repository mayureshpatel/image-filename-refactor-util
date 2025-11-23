package model;

import java.time.Instant;
import java.util.Map;
import java.util.Optional;

public class MetadataSnapshot {
    Optional<Instant> takenAt;
    Optional<String> cameraModel;
    Optional<Integer> width;
    Optional<Integer> height;
    Map<String, String> rawTags;
}

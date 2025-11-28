package org.mayureshpatel.imagefilenamerefactorutil.domain.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class MediaFileWithMetadata {
    private MediaFile mediaFile;
    private MetadataSnapshot metadata;
}

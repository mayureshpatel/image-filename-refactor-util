package model;

import com.drew.metadata.Metadata;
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

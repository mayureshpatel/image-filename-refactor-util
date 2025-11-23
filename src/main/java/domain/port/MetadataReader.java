package domain.port;

import model.MediaFile;
import model.MetadataSnapshot;

public interface MetadataReader {
    MetadataSnapshot readMetadata(MediaFile file) throws MetadataReadException;
}

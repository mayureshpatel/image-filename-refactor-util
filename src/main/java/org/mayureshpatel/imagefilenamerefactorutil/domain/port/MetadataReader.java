package org.mayureshpatel.imagefilenamerefactorutil.domain.port;

import org.mayureshpatel.imagefilenamerefactorutil.domain.model.MediaFile;
import org.mayureshpatel.imagefilenamerefactorutil.domain.model.MetadataSnapshot;

public interface MetadataReader {

    /**
     * Reads metadata from a {@link MediaFile}
     *
     * @param mediaFile the media file
     * @return the metadata snapshot
     */
    MetadataSnapshot readMetadata(MediaFile mediaFile);
}

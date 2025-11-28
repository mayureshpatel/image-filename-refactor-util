package org.mayureshpatel.imagefilenamerefactorutil.port;

import org.mayureshpatel.imagefilenamerefactorutil.model.MediaFile;
import org.mayureshpatel.imagefilenamerefactorutil.model.MetadataSnapshot;

public interface MetadataReader {

    /**
     * Reads metadata from a {@link MediaFile}
     *
     * @param mediaFile the media file
     * @return the metadata snapshot
     */
    MetadataSnapshot readMetadata(MediaFile mediaFile);
}

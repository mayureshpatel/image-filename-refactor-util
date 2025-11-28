package org.mayureshpatel.imagefilenamerefactorutil.domain.port;

import org.mayureshpatel.imagefilenamerefactorutil.domain.model.MediaFile;

public interface FileRenamer {
    void rename(MediaFile file, String newName);
}

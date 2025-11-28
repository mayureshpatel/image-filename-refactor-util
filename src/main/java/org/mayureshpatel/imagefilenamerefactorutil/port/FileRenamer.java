package org.mayureshpatel.imagefilenamerefactorutil.port;

import org.mayureshpatel.imagefilenamerefactorutil.model.MediaFile;

public interface FileRenamer {
    void rename(MediaFile file, String newName);
}

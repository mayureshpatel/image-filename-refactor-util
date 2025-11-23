package domain.port;

import model.MediaFile;

public interface FileRenamer {
    void rename(MediaFile file, String newName);
}

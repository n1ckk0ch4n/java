package repository;
import model.Archive;
import model.File;
import java.util.UUID;

public interface FileRepository {
    File addFile(Archive archive, File file);
    File removeFile(Archive archive, UUID fileId);
}

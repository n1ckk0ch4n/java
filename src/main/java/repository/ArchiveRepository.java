package repository;

import model.Archive;

import java.util.List;
import java.util.Optional;
import java.util.UUID;


public interface ArchiveRepository {
    Archive create (Archive archive);
    Archive update (Archive archive);
    Archive delete (UUID id);
    Optional<Archive> get (UUID id);
    List<Archive> getAll();
}

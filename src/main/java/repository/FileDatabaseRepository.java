package repository;

import exception.FileExceptionNotFound;
import exception.TechnicalException;
import model.Archive;
import model.File;

import javax.sql.DataSource;
import java.sql.*;
import java.util.UUID;

public class FileDatabaseRepository implements FileRepository {

    private final DataSource dataSource;

    public FileDatabaseRepository(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Override
    public File addFile(Archive archive, File file) {
        var sql = """
                INSERT INTO file(id, archive_id, name, content, created_at)
                VALUES (?::UUID, ?::UUID, ?, ?, ?)
                """;
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, file.getId().toString());
            statement.setString(2, archive.getId().toString());
            statement.setString(3, file.getName());
            statement.setString(4, file.getContent());
            statement.setTimestamp(5, Timestamp.valueOf(file.getCreatedAt()));
            statement.executeUpdate();
            return file;
        } catch (SQLException e) {
            throw new TechnicalException("Ошибка при добавлении файла в архив", e);
        }
    }

    @Override
    public File removeFile(Archive archive, UUID fileId) {
        var sql = "DELETE FROM file WHERE id = ?::UUID AND archive_id = ?::UUID";
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, fileId.toString());
            statement.setString(2, archive.getId().toString());
            int deleted = statement.executeUpdate();
            if (deleted == 0) {
                throw new FileExceptionNotFound(fileId);
            }
            return null;
        } catch (SQLException e) {
            throw new TechnicalException("Ошибка при удалении файла из архива", e);
        }
    }
}
package repository;

import exception.ArchiveExceptionNotFound;
import exception.TechnicalException;
import model.Archive;
import model.File;

import javax.sql.DataSource;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class ArchiveDatabaseRepository implements ArchiveRepository {

    private final DataSource dataSource;

    public ArchiveDatabaseRepository(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Override
    public Archive create(Archive archive) {
        var sql = "INSERT INTO archive(id, name, created_at) VALUES (?::UUID, ?, ?)";
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, archive.getId().toString());
            statement.setString(2, archive.getName());
            statement.setTimestamp(3, Timestamp.valueOf(archive.getCreatedAt()));
            statement.executeUpdate();
            return archive;
        } catch (SQLException e) {
            throw new TechnicalException("Ошибка при создании архива", e);
        }
    }

    @Override
    public Archive update(Archive archive) {
        var sql = "UPDATE archive SET name = ? WHERE id = ?::UUID";
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, archive.getName());
            statement.setString(2, archive.getId().toString());
            int updated = statement.executeUpdate();
            if (updated == 0) {
                throw new ArchiveExceptionNotFound(archive.getId());
            }
            return archive;
        } catch (SQLException e) {
            throw new TechnicalException("Ошибка при обновлении архива", e);
        }
    }

    @Override
    public Archive delete(UUID id) {
        var sql = "DELETE FROM archive WHERE id = ?::UUID";
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, id.toString());
            int deleted = statement.executeUpdate();
            if (deleted == 0) {
                throw new ArchiveExceptionNotFound(id);
            }
            return null;
        } catch (SQLException e) {
            throw new TechnicalException("Ошибка при удалении архива", e);
        }
    }

    @Override
    public Optional<Archive> get(UUID id) {
        var sql = "SELECT id, name, created_at FROM archive WHERE id = ?::UUID";
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, id.toString());
            ResultSet rs = statement.executeQuery();
            if (rs.next()) {
                Archive archive = mapRowToArchive(rs);
                loadFiles(connection, archive);
                return Optional.of(archive);
            }
            return Optional.empty();
        } catch (SQLException e) {
            throw new TechnicalException("Ошибка при получении архива", e);
        }
    }

    @Override
    public List<Archive> getAll() {
        var sql = "SELECT id, name, created_at FROM archive ORDER BY created_at";
        try (Connection connection = dataSource.getConnection();
             Statement statement = connection.createStatement()) {
            ResultSet rs = statement.executeQuery(sql);
            List<Archive> result = new ArrayList<>();
            while (rs.next()) {
                Archive archive = mapRowToArchive(rs);
                loadFiles(connection, archive);
                result.add(archive);
            }
            return result;
        } catch (SQLException e) {
            throw new TechnicalException("Ошибка при получении списка архивов", e);
        }
    }

    private void loadFiles(Connection connection, Archive archive) throws SQLException {
        var sql = "SELECT id, name, content, created_at FROM file WHERE archive_id = ?::UUID";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, archive.getId().toString());
            ResultSet rs = statement.executeQuery();
            while (rs.next()) {
                archive.getFiles().add(new File(
                        rs.getObject("id", UUID.class),
                        rs.getString("name"),
                        rs.getString("content"),
                        rs.getTimestamp("created_at").toLocalDateTime()
                ));
            }
        }
    }

    private Archive mapRowToArchive(ResultSet rs) throws SQLException {
        return new Archive(
                rs.getObject("id", UUID.class),
                rs.getString("name"),
                rs.getTimestamp("created_at").toLocalDateTime()
        );
    }
}
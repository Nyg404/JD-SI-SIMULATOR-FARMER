package io.github.nyg404.db.impl;

import io.github.nyg404.db.DataConnection;
import io.github.nyg404.db.dao.UserDAO;
import io.github.nyg404.db.model.UserEntity;
import lombok.extern.slf4j.Slf4j;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

@Slf4j
public class UserDAOImpl implements UserDAO {

    private final DataConnection dataConnection = DataConnection.getInstance();

    @Override
    public UserEntity getUserById(long id) {
        String query = "SELECT level, current_xp, required_xp FROM users WHERE id = ?";

        try (Connection connection = dataConnection.getDataSource().getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(query)) {

            preparedStatement.setLong(1, id);

            var resultSet = preparedStatement.executeQuery();

            if (resultSet.next()) {

                UserEntity user = new UserEntity(id);


                user.setLevel(resultSet.getInt("level"));
                user.setCurrentXp(resultSet.getInt("current_xp"));
                user.setRequiredXp(resultSet.getInt("required_xp"));

                return user;
            }


            return null;

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void updateUser(UserEntity user) {
        String query = "UPDATE users SET level=?, current_xp=?, required_xp=? WHERE id=?";

        try (Connection connection = dataConnection.getDataSource().getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(query)) {

            preparedStatement.setInt(1, user.getLevel());
            preparedStatement.setInt(2, user.getCurrentXp());
            preparedStatement.setInt(3, user.getRequiredXp());
            preparedStatement.setLong(4, user.getId());

            int rows = preparedStatement.executeUpdate();
            log.debug("Обновлено {} строк(и) для пользователя {}", rows, user.getId());

        } catch (SQLException e) {
            log.error("Ошибка при обновлении пользователя {}", user.getId(), e);
            throw new RuntimeException(e);
        }
    }


    public void registerAccount(long id){
        if (isUserExists(id)) {
            log.debug("Пользователь с id {} уже существует", id);
            return;
        }

        try (Connection connection = dataConnection.getDataSource().getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(
                     "INSERT INTO users (id) VALUES (?)"
             )) {

            preparedStatement.setLong(1, id);
            int rows = preparedStatement.executeUpdate();
            log.debug("Успешно добавлен {} строк(и)", rows);

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

    }

    public boolean isUserExists(long id) {
        try (Connection connection = dataConnection.getDataSource().getConnection();
             PreparedStatement stmt = connection.prepareStatement(
                     "SELECT 1 FROM users WHERE id = ?"
             )) {
            stmt.setLong(1, id);
            return stmt.executeQuery().next();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

}

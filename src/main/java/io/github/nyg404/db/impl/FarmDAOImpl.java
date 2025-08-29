package io.github.nyg404.db.impl;

import io.github.nyg404.db.DataConnection;
import io.github.nyg404.db.dao.FarmDAO;
import io.github.nyg404.db.model.FarmEntity;
import io.github.nyg404.db.model.UserEntity;
import io.github.nyg404.farm.FarmModules;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Slf4j
public class FarmDAOImpl implements FarmDAO {

    private final DataConnection dataConnection = DataConnection.getInstance();
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public FarmEntity getFarmById(UUID id) {
        String query = "SELECT modules FROM farms WHERE id = ?";
        String ownerQuery = "SELECT user_id, chat_id FROM ownerfarms WHERE farm_id = ?";
        try (Connection conn = dataConnection.getDataSource().getConnection();
             PreparedStatement psFarm = conn.prepareStatement(query);
             PreparedStatement psOwner = conn.prepareStatement(ownerQuery)) {
            // Получаем данные фермы
            psFarm.setObject(1, id);
            var rsFarm = psFarm.executeQuery();
            if (rsFarm.next()) {
                String modulesJson = rsFarm.getString("modules");
                // Получаем владельца и chatId
                psOwner.setObject(1, id);
                var rsOwner = psOwner.executeQuery();
                String chatId = "";
                long ownerId = 0;
                if (rsOwner.next()) {
                    ownerId = rsOwner.getLong("user_id");
                    chatId = rsOwner.getString("chat_id");
                }
                FarmEntity farm = new FarmEntity(id, chatId);
                farm.setOwner(new UserEntity(ownerId));
                farm.setModules(objectMapper.readValue(modulesJson, FarmModules.class));
                farm.setMembers(getMembers(id));
                return farm;
            }
            return null;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public FarmEntity getFarmByOwnerIdAndChatId(long ownerId, String chatId) {
        String query = "SELECT farm_id FROM ownerfarms WHERE user_id = ? AND chat_id = ?";
        try (Connection conn = dataConnection.getDataSource().getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setLong(1, ownerId);
            ps.setString(2, chatId);
            var rs = ps.executeQuery();
            if (rs.next()) {
                UUID farmId = (UUID) rs.getObject("farm_id");
                return getFarmById(farmId);
            }
            return null;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void saveFarm(FarmEntity farm, long ownerId) {
        // Сохраняем ферму
        String farmQuery = "INSERT INTO farms (id, modules) VALUES (?, ?::jsonb) " +
                "ON CONFLICT (id) DO UPDATE SET modules = ?::jsonb";
        try (Connection conn = dataConnection.getDataSource().getConnection();
             PreparedStatement psFarm = conn.prepareStatement(farmQuery)) {
            String modulesJson = objectMapper.writeValueAsString(farm.getModules());
            psFarm.setObject(1, farm.getId());
            psFarm.setString(2, modulesJson);
            psFarm.setString(3, modulesJson);
            psFarm.executeUpdate();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        // Сохраняем связь в ownerfarms
        String ownerQuery = "INSERT INTO ownerfarms (user_id, farm_id, chat_id) VALUES (?, ?, ?) " +
                "ON CONFLICT (user_id, farm_id, chat_id) DO NOTHING";
        try (Connection conn = dataConnection.getDataSource().getConnection();
             PreparedStatement psOwner = conn.prepareStatement(ownerQuery)) {
            psOwner.setLong(1, ownerId);
            psOwner.setObject(2, farm.getId());
            psOwner.setString(3, farm.getChatId());
            psOwner.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void addMember(UUID farmId, UserEntity user, String role) {
        String query = "INSERT INTO farm_members(farm_id, user_id, role) VALUES (?, ?, ?) " +
                "ON CONFLICT (farm_id, user_id) DO NOTHING";
        try (Connection conn = dataConnection.getDataSource().getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setObject(1, farmId);
            ps.setLong(2, user.getId());
            ps.setString(3, role);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void removeMember(UUID farmId, long userId) {
        String query = "DELETE FROM farm_members WHERE farm_id = ? AND user_id = ?";
        try (Connection conn = dataConnection.getDataSource().getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setObject(1, farmId);
            ps.setLong(2, userId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public List<UserEntity> getMembers(UUID farmId) {
        String query = "SELECT user_id FROM farm_members WHERE farm_id = ?";
        List<UserEntity> members = new ArrayList<>();
        try (Connection conn = dataConnection.getDataSource().getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setObject(1, farmId);
            var rs = ps.executeQuery();
            while (rs.next()) {
                members.add(new UserEntity(rs.getLong("user_id")));
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return members;
    }
}
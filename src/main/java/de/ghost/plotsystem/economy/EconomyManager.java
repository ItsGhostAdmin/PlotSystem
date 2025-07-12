package de.ghost.plotsystem.economy;

import de.ghost.plotsystem.main.Main;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.UUID;

public class EconomyManager {

    private final EconomySQLManager mysql;

    public EconomyManager(EconomySQLManager mysql) {
        this.mysql = mysql;
    }

    public boolean hasAccount(UUID uuid) {
        try (PreparedStatement ps = mysql.getConnection().prepareStatement("SELECT uuid FROM economy WHERE uuid = ?")) {
            ps.setString(1, uuid.toString());
            return ps.executeQuery().next();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public void createAccount(UUID uuid, double money, double bank) {
        try (PreparedStatement ps = mysql.getConnection().prepareStatement("INSERT INTO economy (uuid, money, bank) VALUES (?, ?, ?)")) {
            ps.setString(1, uuid.toString());
            ps.setString(2, String.valueOf(money));
            ps.setString(3, String.valueOf(bank));
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public double getMoney(UUID uuid) {
        return getValue(uuid, "money");
    }

    public double getBank(UUID uuid) {
        return getValue(uuid, "bank");
    }

    private double getValue(UUID uuid, String column) {
        try (PreparedStatement ps = mysql.getConnection().prepareStatement("SELECT " + column + " FROM economy WHERE uuid = ?")) {
            ps.setString(1, uuid.toString());
            ResultSet rs = ps.executeQuery();
            return rs.next() ? rs.getDouble(column) : 0;
        } catch (SQLException e) {
            return 0;
        }
    }

    public void setMoney(UUID uuid, double amount) {
        setValue(uuid, "money", amount);
    }

    public void setBank(UUID uuid, double amount) {
        setValue(uuid, "bank", amount);
    }

    private void setValue(UUID uuid, String column, double amount) {
        try (PreparedStatement ps = mysql.getConnection().prepareStatement("UPDATE economy SET " + column + " = ? WHERE uuid = ?")) {
            ps.setDouble(1, amount);
            ps.setString(2, uuid.toString());
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void addMoney(UUID uuid, double amount) {
        setMoney(uuid, getMoney(uuid) + amount);
    }

    public void removeMoney(UUID uuid, double amount) {
        setMoney(uuid, getMoney(uuid) - amount);
    }

    public void addBank(UUID uuid, double amount) {
        setBank(uuid, getBank(uuid) + amount);
    }

    public void removeBank(UUID uuid, double amount) {
        setBank(uuid, getBank(uuid) - amount);
    }

    public boolean hasEnoughMoney(UUID uuid, double amount) {
        return getMoney(uuid) >= amount;
    }

}

package com.pronchenko.labs.repository;

import com.pronchenko.labs.entity.Recipe;
import com.pronchenko.labs.exception.RepositoryException;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class JdbcRecipeRepository implements RecipeRepository {

    private final ConnectionFactory connectionFactory;

    private final String schema;

    private final String table;

    public JdbcRecipeRepository(ConnectionFactory connectionFactory, String schema, String table) {
        this.connectionFactory = connectionFactory;
        this.schema = '"' + schema + '"';
        this.table = this.schema + "." + '"' + table + '"';
    }

    @Override
    public int save(Recipe recipe) {
        String sql = "INSERT INTO " + table + " (name, calories) VALUES (?, ?) RETURNING id";

        try (
                Connection conn = connectionFactory.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, recipe.getName());
            ps.setObject(2, recipe.getCalories());

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    int id = rs.getInt(1);
                    recipe.setId(id);
                    return id;
                }
                throw new RepositoryException("Failed to save Recipe: no id returned", null);
            }
        } catch (SQLException e) {
            throw new RepositoryException("Failed to save Recipe", e);
        }
    }

    @Override
    public Recipe findById(int id) {
        String sql = "SELECT id, name, calories FROM " + table + " WHERE id = ?";

        try (
                Connection conn = connectionFactory.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        } catch (SQLException e) {
            throw new RepositoryException("Failed to fetch Recipe by id", e);
        }
    }

    public Recipe findByField(String name) {
        String sql = "SELECT id, name, calories FROM " + table + " WHERE name = ?";

        try (
                Connection conn = connectionFactory.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, name);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        } catch (SQLException e) {
            throw new RepositoryException("Failed to fetch Recipe by name", e);
        }
    }

    public List<Recipe> findAll() {
        String sql = "SELECT id, name, calories FROM " + table + " ORDER BY name, id";

        try (
                Connection conn = connectionFactory.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {

            List<Recipe> result = new ArrayList<>(rs.getFetchSize());
            while (rs.next()) {
                result.add(map(rs));
            }
            return result;
        } catch (SQLException e) {
            throw new RepositoryException("Failed to fetch all Recipes", e);
        }
    }

    @Override
    public boolean update(Recipe recipe) {
        String sql = "UPDATE " + table + " SET name = ?, calories = ? WHERE id = ?";

        try (
                Connection conn = connectionFactory.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, recipe.getName());
            ps.setObject(2, recipe.getCalories());
            ps.setInt(3, recipe.getId());

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RepositoryException("Failed to update Recipe", e);
        }
    }

    @Override
    public void deleteById(int id) {
        String sql = "DELETE FROM " + table + " WHERE id = ?";

        try (
                Connection conn = connectionFactory.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RepositoryException("Failed to delete Recipe by id", e);
        }
    }

    private static Recipe map(ResultSet rs) throws SQLException {
        Integer id = (Integer) rs.getObject("id");
        String name = rs.getString("name");
        Integer calories = (Integer) rs.getObject("calories");
        return new Recipe(id, name, calories);
    }



}

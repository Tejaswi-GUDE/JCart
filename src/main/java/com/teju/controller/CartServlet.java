package com.teju.controller;

import com.google.gson.Gson;
import com.teju.config.DatabaseConnection;
import com.teju.model.CartItem;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.BufferedReader;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

// Mapped to "/api/cart" to handle all cart-related actions.
@WebServlet("/api/cart")
public class CartServlet extends HttpServlet {

    // GET: Fetches all items in the cart.
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        List<CartItem> cartItems = new ArrayList<>();
        // SQL to join cart and products tables to get full item details.
        String sql = "SELECT c.id, p.name, p.price, c.quantity, p.image_url FROM cart c JOIN products p ON c.product_id = p.id";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                CartItem item = new CartItem();
                item.setId(rs.getInt("id"));
                item.setName(rs.getString("name"));
                item.setPrice(rs.getDouble("price"));
                item.setQuantity(rs.getInt("quantity"));
                item.setImageUrl(rs.getString("image_url"));
                cartItems.add(item);
            }
        } catch (SQLException e) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            e.printStackTrace();
            return;
        }

        String json = new Gson().toJson(cartItems);
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");
        resp.getWriter().write(json);
    }

    // POST: Adds a new item to the cart.
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        // Read the product ID from the request body.
        StringBuilder sb = new StringBuilder();
        BufferedReader reader = req.getReader();
        String line;
        while ((line = reader.readLine()) != null) {
            sb.append(line);
        }
        CartItem itemToAdd = new Gson().fromJson(sb.toString(), CartItem.class);
        int productId = itemToAdd.getProductId();

        // Check if the item is already in the cart.
        String checkSql = "SELECT * FROM cart WHERE product_id = ?";
        String updateSql = "UPDATE cart SET quantity = quantity + 1 WHERE product_id = ?";
        String insertSql = "INSERT INTO cart (product_id, quantity) VALUES (?, 1)";

        try (Connection conn = DatabaseConnection.getConnection()) {
            PreparedStatement checkStmt = conn.prepareStatement(checkSql);
            checkStmt.setInt(1, productId);
            ResultSet rs = checkStmt.executeQuery();

            if (rs.next()) { // If item exists, update quantity.
                PreparedStatement updateStmt = conn.prepareStatement(updateSql);
                updateStmt.setInt(1, productId);
                updateStmt.executeUpdate();
            } else { // If not, insert a new row.
                PreparedStatement insertStmt = conn.prepareStatement(insertSql);
                insertStmt.setInt(1, productId);
                insertStmt.executeUpdate();
            }
            resp.setStatus(HttpServletResponse.SC_CREATED); // Success status
        } catch (SQLException e) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            e.printStackTrace();
        }
    }

    // DELETE: Removes an item from the cart.
    @Override
    protected void doDelete(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        // The item ID to delete is passed as a URL parameter, e.g., /api/cart?id=123
        int cartItemId = Integer.parseInt(req.getParameter("id"));
        String sql = "DELETE FROM cart WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, cartItemId);
            stmt.executeUpdate();
            resp.setStatus(HttpServletResponse.SC_NO_CONTENT); // Success, no content to return.
        } catch (SQLException e) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            e.printStackTrace();
        }
    }
}

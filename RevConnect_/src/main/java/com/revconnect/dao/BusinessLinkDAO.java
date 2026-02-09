package com.revconnect.dao;

import com.revconnect.model.BusinessLink;
import com.revconnect.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class BusinessLinkDAO {

    // ✅ Add Link
    public boolean addLink(BusinessLink link) {

        String sql = """
            INSERT INTO business_links
            (link_id, business_id, link_title, link_url, created_at)
            VALUES (business_links_seq.NEXTVAL, ?, ?, ?, CURRENT_TIMESTAMP)
        """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, link.getBusinessId());
            ps.setString(2, link.getLinkTitle());
            ps.setString(3, link.getLinkUrl());

            return ps.executeUpdate() > 0;

        } catch (Exception e) {
            e.printStackTrace();
        }

        return false;
    }


    // ✅ View Links
    public List<BusinessLink> getLinksByBusiness(int businessId) {

        List<BusinessLink> links = new ArrayList<>();

        String sql = """
            SELECT link_id, link_title, link_url, created_at
            FROM business_links
            WHERE business_id = ?
            ORDER BY link_id DESC
        """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, businessId);

            ResultSet rs = ps.executeQuery();

            while (rs.next()) {

                BusinessLink link = new BusinessLink();
                link.setLinkId(rs.getInt("link_id"));
                link.setLinkTitle(rs.getString("link_title"));
                link.setLinkUrl(rs.getString("link_url"));
                link.setCreatedAt(rs.getTimestamp("created_at"));

                links.add(link);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return links;
    }


    // ✅ Delete Link
    public boolean deleteLink(int linkId, int businessId) {

        String sql = """
            DELETE FROM business_links
            WHERE link_id = ? AND business_id = ?
        """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, linkId);
            ps.setInt(2, businessId);

            return ps.executeUpdate() > 0;

        } catch (Exception e) {
            e.printStackTrace();
        }

        return false;
    }
}

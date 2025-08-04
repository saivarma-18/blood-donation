package com.example.Blood.Donation.controller;

import java.sql.Connection;
import java.sql.Date;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.Blood.model.Donor;

@Controller
public class BloodDonationController {

    @Value("${spring.datasource.url}")
    private String dbUrl;
    @Value("${spring.datasource.username}")
    private String dbUsername;
    @Value("${spring.datasource.password}")
    private String dbPassword;

    /* 
     * TASK 1: Implement the getConnection() method to establish a connection to the database.
     */
    public Connection getConnection() {
        Connection conn = null;
        try {
            conn = DriverManager.getConnection(dbUrl, dbUsername, dbPassword);
            System.out.println("Connection established successfully");
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return conn;
    }

    /*
     * TASK 2: Implement the home() method to return the home page "index.html" with a list of all blood donors.
     * Call getAllDonors() method to get the list of all donors.
     */
    @GetMapping("/")
    public String home(Model model) {
        List<Donor> donors = getAllDonors();
        model.addAttribute("donors", donors);
        return "index";
    }

    /*
     * This method returns a list of all donors from the database.
     */
    private List<Donor> getAllDonors() {
        List<Donor> donors = new ArrayList<>();
        try (Connection conn = getConnection()) {
            String sql = "SELECT * FROM donors";
            PreparedStatement statement = conn.prepareStatement(sql);
            ResultSet resultSet = statement.executeQuery();
            while(resultSet.next()) {
                Donor donor = new Donor();
                donor.setId(resultSet.getLong("id"));
                donor.setName(resultSet.getString("name"));
                donor.setBloodGroup(resultSet.getString("blood_group"));
                donor.setContactNumber(resultSet.getString("contact_number"));
                
                Date sqlDate=resultSet.getDate("last_donation_date");
                if(sqlDate != null)
                {
                    donor.setLastDonationDate(sqlDate.toLocalDate());
                }
                donors.add(donor);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return donors;
    }

    /*
     * TASK 3: Implement the feature to add a new blood donor.
     * Implement showAddDonorForm() to display the add-donor form
     * Implement addDonor() to store donor details in the database
     */
    @GetMapping("/add")
    public String showAddDonorForm(Model model) {
        model.addAttribute("donor", new Donor());
        return "add-donor";
    }

    @PostMapping("/add")
    public String addDonor(@ModelAttribute Donor donor, Model model) {
        try (Connection conn = getConnection()) {
            String sql = "INSERT INTO donors (id, name, blood_group, contact_number, last_donation_date) VALUES (?, ?, ?, ?, ?)";
            PreparedStatement statement = conn.prepareStatement(sql);
            statement.setLong(1, donor.getId());
            statement.setString(2, donor.getName());
            statement.setString(3, donor.getBloodGroup());
            statement.setString(4, donor.getContactNumber());
            
            if(donor.getLastDonationDate() != null) {
                statement.setDate(5,java.sql.Date.valueOf(donor.getLastDonationDate()));
            } else {
                statement.setNull(5, java.sql.Types.DATE);
            } 
            statement.executeUpdate();

            model.addAttribute("success", "Successfully added donor " + donor.getName());
            Donor newDonor = new Donor();
            model.addAttribute("donor",newDonor);
            return "add-donor";
        } catch (SQLException e) {
            model.addAttribute("error", "Error adding donor " + e.getMessage());
            e.printStackTrace();
            return "add-donor";
        }

    }

    /*
     * TASK 4: Implement the feature to search donors by name.
     * Implement searchDonors() to fetch donors by name from the database.
     */
    @GetMapping("/search")
    public String searchDonors(@RequestParam String blood_group, Model model) {
        List<Donor> donors = new ArrayList<>();
        try (Connection conn = getConnection()) {
            String sql = "SELECT * FROM donors WHERE blood_group LIKE ?";
            PreparedStatement statement = conn.prepareStatement(sql);
            statement.setString(1, "%" + blood_group + "%");
            ResultSet resultSet = statement.executeQuery();
            while (resultSet.next()) {
                Donor donor = new Donor();
                donor.setId(resultSet.getLong("id"));
                donor.setName(resultSet.getString("name"));
                donor.setBloodGroup(resultSet.getString("blood_group"));
                donor.setContactNumber(resultSet.getString("contact_number"));
                
                Date sqlDate = resultSet.getDate("last_donation_date");
                donor.setLastDonationDate(sqlDate != null ? sqlDate.toLocalDate():null);
                donors.add(donor);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        model.addAttribute("donors", donors);
        return "index";
    }

    /*
     * TASK 5: Implement the feature to edit a donor's details.
     * Implement showEditForm() to display the edit-donor form
     * Implement editDonor() to update donor details in the database.
     */
    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable Long id, Model model) {
        try {
            Donor donor = getDonorById(id);
            model.addAttribute("donor", donor);
            return "edit-donor";
        } catch (Exception e) {

            model.addAttribute("error", e.getMessage());
            return "index";
        }
    }

    private Donor getDonorById(Long id) throws Exception {
        Donor donor = new Donor();
        try (Connection conn = getConnection()) {
            String sql = "SELECT * FROM donors WHERE id = ?";
            PreparedStatement statement = conn.prepareStatement(sql);
            statement.setLong(1, id);
            ResultSet resultSet = statement.executeQuery();
            if (resultSet.next()) {
                donor.setId(resultSet.getLong("id"));
                donor.setName(resultSet.getString("name"));
                donor.setBloodGroup(resultSet.getString("blood_group"));
                donor.setContactNumber(resultSet.getString("contact_number"));
                
                Date sqlDate = resultSet.getDate("last_donation_date");
                donor.setLastDonationDate(sqlDate != null ? sqlDate.toLocalDate():null);
            } else {
                throw new Exception("Donor not found");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return donor;
    }

    @PostMapping("/edit/{id}")
    public String editDonor(@PathVariable long id, @ModelAttribute Donor donor, Model model) {
        try (Connection conn = getConnection()) {
            String sql = "UPDATE donors SET name = ?, blood_group = ?, contact_number = ?, last_donation_date = ? WHERE id = ?";
            PreparedStatement statement = conn.prepareStatement(sql);
            statement.setString(1, donor.getName());
            statement.setString(2, donor.getBloodGroup());
            statement.setString(3, donor.getContactNumber());
            
            if(donor.getLastDonationDate() != null) {
                statement.setDate(4,Date.valueOf(donor.getLastDonationDate()));
            } else {
                statement.setNull(4,java.sql.Types.DATE);
            }
            
            statement.setLong(5, id);
            
            int rowsAffected = statement.executeUpdate();
            System.out.println("Rows affected: " + rowsAffected);
            if(rowsAffected == 0) {
                model.addAttribute("error", "No donor updated, possibly invalid ID.");
                return "edit-donor";
            }

            model.addAttribute("success", "Successfully updated donor " + donor.getName());
            return "edit-donor";
        } catch (SQLException e) {
            model.addAttribute("error", "Error updating donor " + e.getMessage());
            e.printStackTrace();
            return "edit-donor";
        }
    }

    /*
     * TASK 6: Implement the feature to delete a donor.
     * Implement showDeleteForm() to display the delete-donor form.
     * Implement deleteDonor() to delete donor details from the database.
     */
    @GetMapping("/delete/{id}")
    public String showDeleteForm(@PathVariable Long id, Model model) {
        try {
            Donor donor = getDonorById(id);
            model.addAttribute("donor", donor);
            return "delete-donor";
        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
            return "index";
        }
    }

    @PostMapping("/delete/{id}")
    public String deleteDonor(@PathVariable long id, Model model, RedirectAttributes redirectAttributes) {
        try (Connection conn = getConnection()) {
            String sql = "DELETE FROM donors WHERE id = ?";
            PreparedStatement statement = conn.prepareStatement(sql);
            statement.setLong(1, id);
            statement.executeUpdate();
            redirectAttributes.addFlashAttribute("success", "Donor with ID " + id + " has been successfully deleted!");

            return "redirect:/";
        } catch (SQLException e) {
            model.addAttribute("error", "Error deleting donor " + e.getMessage());
            e.printStackTrace();
            return "delete-donor";
        }
    }
}

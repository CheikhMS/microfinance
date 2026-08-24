package sn.iage.isi.microfinance;

import org.junit.jupiter.api.Test;
import sn.iage.isi.microfinance.dao.UserDAO;
import sn.iage.isi.microfinance.model.User;

import static org.junit.jupiter.api.Assertions.*;

public class UserDAOTest {

    @Test
    void testSaveAndFindByLogin() {

        UserDAO userDAO = new UserDAO();

        String loginTest = "admin_test_" + System.currentTimeMillis();

        User user = new User();
        user.setNom("Test");
        user.setPrenom("Admin");
        user.setLogin(loginTest);
        user.setMotDePasse("password");
        user.setRole("ADMIN");
        user.setActif(true);

        User savedUser = userDAO.save(user);

        assertNotNull(savedUser);
        assertNotNull(savedUser.getId());

        User foundUser = userDAO.findByLogin(loginTest);

        assertNotNull(foundUser);
        assertEquals(loginTest, foundUser.getLogin());
        assertEquals(savedUser.getId(), foundUser.getId());
        System.out.println("=================================");
        System.out.println("USER DAO fonctionne !");
        System.out.println("ID : " + foundUser.getId());
        System.out.println("Login : " + foundUser.getLogin());
        System.out.println("=================================");
    }
}
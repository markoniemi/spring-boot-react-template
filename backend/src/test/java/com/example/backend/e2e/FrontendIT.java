package com.example.backend.e2e;

import com.example.backend.IntegrationTestBase;
import com.example.backend.e2e.pages.ItemsPage;
import com.example.backend.e2e.pages.ItemFormPage;
import com.example.backend.e2e.pages.LoginPage;
import io.github.bonigarcia.wdm.WebDriverManager;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.springframework.boot.test.web.server.LocalServerPort;

import static org.junit.jupiter.api.Assertions.assertTrue;

public class FrontendIT extends IntegrationTestBase {

    @LocalServerPort
    private int port;

    private WebDriver driver;
    private ItemsPage homePage;
    private LoginPage loginPage;
    private ItemFormPage itemFormPage;

    @BeforeAll
    static void setupClass() {
        WebDriverManager.chromedriver().setup();
    }

    @BeforeEach
    void setup() {
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--headless");
        options.addArguments("--disable-gpu");
        options.addArguments("--window-size=1920,1080");
        driver = new ChromeDriver(options);
        
        homePage = new ItemsPage(driver);
        loginPage = new LoginPage(driver);
        itemFormPage = new ItemFormPage(driver);
    }

    @AfterEach
    void teardown() {
        if (driver != null) {
            driver.quit();
        }
    }

    @Test
    void loginAndItemManagement() {
        // 1. Navigate to Home Page
        driver.get("http://localhost:8080");

        // 2. Login
        homePage.clickLogin();
        
        // 3. Login on Auth Server
        loginPage.login("user", "password");
        
        // 4. Add Item
        homePage.clickAddItem();
        itemFormPage.fillForm("Test Item", "This is a test item");
        itemFormPage.submit();

        // 5. Verify Item Added
        assertTrue(homePage.isItemPresent("Test Item"), "Item should be present after addition");

        // 6. Delete Item (Cleanup)
        homePage.deleteItem("Test Item");
    }
}

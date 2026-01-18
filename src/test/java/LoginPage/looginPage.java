package LoginPage;

import java.io.IOException;

import org.openqa.selenium.WebElement;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Listeners;
import org.testng.annotations.Test;

import GenericUtitlity.BaseClass;
import GenericUtitlity.ListenerUtility;
import ObjectRepository.HomePage;
import ObjectRepository.LoginPage;

@Listeners(ListenerUtility.class)
public class looginPage extends BaseClass {

    @BeforeClass
    public void loginBeforeClass() throws IOException {

        // Read credentials from property file (Grid safe)
        String email = futil.getReadDatafromProperty("email");
        String password = futil.getReadDatafromProperty("password");

        performLogin(email, password);
    }

    @Test(priority = 1)
    public void verifyLogoutVisible() {

        LoginPage lp = new LoginPage(getDriver());
        WebElement logoutElement =
                wutil.waitForElementToBeVisible(getDriver(), lp.getLogout(), 20);

        Assert.assertNotNull(logoutElement, "❌ Logout element not visible");
    }

    @Test(priority = 2)
    public void verifyHomeIcon() {

        HomePage hp = new HomePage(getDriver());
        WebElement icon =
                wutil.waitForElementToBeVisible(getDriver(), hp.getIcon(), 20);

        Assert.assertTrue(icon.isDisplayed(), "❌ Icon is not displayed");
        Assert.assertTrue(icon.isEnabled(), "❌ Icon is not enabled");
    }
}

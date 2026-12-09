package com.poly.sof309.ui.tests;

import com.poly.sof309.ui.pages.LoginPage;
import com.poly.sof309.ui.pages.ProductPage;
import com.poly.sof309.ui.pages.RegisterPage;
import com.poly.sof309.ui.pages.RegisterPage.Registration;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import static org.testng.Assert.assertEquals;

public class LoginTest extends UiTestSupport {
    @Test(groups = "smoke", description = "Nhân viên đăng nhập và thấy bảng sản phẩm")
    public void staffCanLoginAndManageProducts() {
        loginAsStaff();

        ProductPage products = new ProductPage(driver, baseUrl);
        products.open();
        assertEquals(products.waitForUrl("/staff/products"), baseUrl + "/staff/products");
    }

    @DataProvider(name = "loginAccounts")
    public Object[][] loginAccounts() {
        return new Object[][] {
            {LoginScenario.VALID_CUSTOMER, "/customer/orders"},
            {LoginScenario.WRONG_PASSWORD, "/login"},
            {LoginScenario.UNKNOWN_CUSTOMER, "/login"}
        };
    }

    @Test(groups = "regression", dataProvider = "loginAccounts",
            description = "Đăng nhập với nhiều bộ dữ liệu tài khoản")
    public void loginWithAccountData(LoginScenario scenario, String expectedPath) {
        LoginPage login = new LoginPage(driver, baseUrl);
        String username = "unknown" + runId();
        String password = "Wrong" + runId();
        if (scenario != LoginScenario.UNKNOWN_CUSTOMER) {
            Registration customer = sampleAccount();
            RegisterPage register = new RegisterPage(driver, baseUrl);
            register.open();
            register.register(customer, customer.password());
            login.waitForUrl("/login?success=registered");
            username = customer.username();
            if (scenario == LoginScenario.VALID_CUSTOMER) {
                password = customer.password();
            }
        }

        login.open();
        login.login(username, password);

        assertEquals(login.waitForUrl(expectedPath), baseUrl + expectedPath);
        if (scenario != LoginScenario.VALID_CUSTOMER) {
            assertEquals(login.messageTitle(), "ĐĂNG NHẬP THẤT BẠI");
        }
    }

    enum LoginScenario {
        VALID_CUSTOMER,
        WRONG_PASSWORD,
        UNKNOWN_CUSTOMER
    }
}

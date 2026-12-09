package com.poly.sof309.ui.tests;

import com.poly.sof309.ui.pages.LoginPage;
import com.poly.sof309.ui.pages.RegisterPage;
import com.poly.sof309.ui.pages.RegisterPage.Registration;
import org.testng.annotations.Test;

import static org.testng.Assert.assertEquals;

public class RegisterTest extends UiTestSupport {
    @Test(groups = "regression", description = "Đăng ký thành công và đăng nhập bằng tài khoản mới")
    public void customerCanRegisterAndLogin() {
        Registration account = sampleAccount();
        RegisterPage register = new RegisterPage(driver, baseUrl);
        register.open();
        register.register(account, account.password());

        LoginPage login = new LoginPage(driver, baseUrl);
        assertEquals(login.messageTitle(), "Đăng ký thành công");
        assertEquals(login.waitForUrl("/login?success=registered"), baseUrl + "/login?success=registered");

        login.login(account.username(), account.password());
        assertEquals(login.waitForUrl("/customer/orders"), baseUrl + "/customer/orders");
    }

    @Test(groups = "regression", description = "Xác nhận mật khẩu khác bị từ chối")
    public void mismatchedPasswordShowsError() {
        Registration account = sampleAccount();
        RegisterPage register = new RegisterPage(driver, baseUrl);
        register.open();
        register.register(account, "Different123");

        assertEquals(register.errorMessage(), "Mật khẩu xác nhận không khớp.");
        assertEquals(register.waitForUrl("/register"), baseUrl + "/register");
    }
}

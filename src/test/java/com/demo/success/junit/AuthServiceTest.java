package com.demo.success.junit;

import com.demo.model.User;
import com.demo.repository.DataStore;
import com.demo.service.AuthService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("JUnit 5 - AuthService Unit Tests (Success)")
class AuthServiceTest {

    private AuthService authService;

    @BeforeEach
    void setUp() {
        DataStore.getInstance().reset();
        authService = new AuthService();
    }

    @Test
    @DisplayName("TC_JU_01: Đăng nhập thành công với tài khoản active hợp lệ")
    void testLoginSuccess() {
        User user = authService.login("admin", "Admin123");
        assertNotNull(user);
        assertEquals("admin", user.getUsername());
        assertEquals("ADMIN", user.getRole());
        assertTrue(user.isActive());
    }

    @Test
    @DisplayName("TC_JU_02: Đăng nhập thất bại khi sai mật khẩu hoặc rỗng/null")
    void testLoginInvalidCredentials() {
        assertNull(authService.login("admin", "WrongPass1"));
        assertNull(authService.login("nonexistent", "Admin123"));
        assertNull(authService.login(null, "Admin123"));
        assertNull(authService.login("   ", "Admin123"));
        assertNull(authService.login("admin", ""));
    }

    @Test
    @DisplayName("TC_JU_03: Đăng nhập tài khoản bị khóa ném IllegalStateException")
    void testLoginLockedUserThrowsException() {
        IllegalStateException ex = assertThrows(
                IllegalStateException.class,
                () -> authService.login("locked", "Locked123")
        );
        assertTrue(ex.getMessage().contains("khóa"));
    }

    @ParameterizedTest
    @DisplayName("TC_JU_04: Kiểm tra quy tắc mật khẩu theo giá trị biên (BR-AUTH-02)")
    @CsvSource({
            "Abc123, true",
            "Abc12, false",
            "abcdef, false",
            "123456, false",
            "Abc 123, false",
            "Abcdefghijklmnopqrstuvwxyz123456, true",
            "Abcdefghijklmnopqrstuvwxyz1234567, false"
    })
    void testIsValidPasswordBoundary(String password, boolean expected) {
        assertEquals(expected, authService.isValidPassword(password));
    }

    @Test
    @DisplayName("TC_JU_05: Đăng ký tài khoản mới thành công với dữ liệu hợp lệ")
    void testRegisterSuccess() {
        User created = authService.register("new_user01", "newuser01@clinic.vn", "Pass123", "Pass123");
        assertNotNull(created);
        assertTrue(created.getId() > 0);
        assertEquals("new_user01", created.getUsername());
        assertEquals("USER", created.getRole());
        assertTrue(created.isActive());
    }

    @ParameterizedTest
    @DisplayName("TC_JU_06: Đăng ký thất bại khi username, email, password hoặc confirmPassword không hợp lệ")
    @ValueSource(strings = {"ab", "user@name", "admin"})
    void testRegisterInvalidUsername(String badUsername) {
        assertThrows(
                IllegalArgumentException.class,
                () -> authService.register(badUsername, "valid@clinic.vn", "Pass123", "Pass123")
        );
    }

    @Test
    @DisplayName("TC_JU_07: Đăng ký thất bại khi xác nhận mật khẩu không khớp hoặc email sai định dạng")
    void testRegisterMismatchPasswordAndInvalidEmail() {
        assertThrows(
                IllegalArgumentException.class,
                () -> authService.register("valid_user", "invalid-email", "Pass123", "Pass123")
        );
        assertThrows(
                IllegalArgumentException.class,
                () -> authService.register("valid_user", "valid@clinic.vn", "Pass123", "Diff123")
        );
    }
}

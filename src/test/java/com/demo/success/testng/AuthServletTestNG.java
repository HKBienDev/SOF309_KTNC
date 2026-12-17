package com.demo.success.testng;

import com.demo.model.User;
import com.demo.service.AuthService;
import com.demo.servlet.LoginServlet;
import com.demo.servlet.LogoutServlet;
import com.demo.servlet.RegisterServlet;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

public class AuthServletTestNG {

    private AuthService authService;
    private HttpServletRequest req;
    private HttpServletResponse resp;
    private HttpSession session;
    private RequestDispatcher dispatcher;

    @BeforeMethod(alwaysRun = true)
    public void setUp() {
        authService = mock(AuthService.class);
        req = mock(HttpServletRequest.class);
        resp = mock(HttpServletResponse.class);
        session = mock(HttpSession.class);
        dispatcher = mock(RequestDispatcher.class);

        when(req.getContextPath()).thenReturn("");
        when(req.getRequestDispatcher(anyString())).thenReturn(dispatcher);
    }

    @Test(groups = {"smoke", "regression"}, description = "TC_NG_01: LoginServlet.doGet khi chưa đăng nhập forward về login.jsp")
    public void testLoginDoGetUnauthenticated() throws Exception {
        when(req.getSession(false)).thenReturn(null);

        LoginServlet servlet = new LoginServlet(authService);
        servlet.doGet(req, resp);

        verify(req).getRequestDispatcher("/WEB-INF/views/login.jsp");
        verify(dispatcher).forward(req, resp);
    }

    @Test(groups = {"smoke", "regression"}, description = "TC_NG_02: LoginServlet.doPost đăng nhập thành công tạo session và redirect /services")
    public void testLoginDoPostSuccess() throws Exception {
        User admin = new User(1, "admin", "admin@clinic.vn", "Admin123", "ADMIN", true);
        when(req.getParameter("username")).thenReturn("admin");
        when(req.getParameter("password")).thenReturn("Admin123");
        when(authService.login("admin", "Admin123")).thenReturn(admin);
        when(req.getSession(true)).thenReturn(session);

        LoginServlet servlet = new LoginServlet(authService);
        servlet.doPost(req, resp);

        verify(session).setAttribute("currentUser", admin);
        verify(resp).sendRedirect("/services");
    }

    @Test(groups = {"regression"}, description = "TC_NG_03: LoginServlet.doPost sai thông tin gán error và forward login.jsp")
    public void testLoginDoPostInvalidCredentials() throws Exception {
        when(req.getParameter("username")).thenReturn("admin");
        when(req.getParameter("password")).thenReturn("WrongPass");
        when(authService.login("admin", "WrongPass")).thenReturn(null);

        LoginServlet servlet = new LoginServlet(authService);
        servlet.doPost(req, resp);

        verify(req).setAttribute(eq("error"), anyString());
        verify(req).getRequestDispatcher("/WEB-INF/views/login.jsp");
        verify(dispatcher).forward(req, resp);
    }

    @Test(groups = {"regression"}, description = "TC_NG_04: LoginServlet.doPost tài khoản bị khóa gán error và forward login.jsp")
    public void testLoginDoPostLockedAccount() throws Exception {
        when(req.getParameter("username")).thenReturn("locked");
        when(req.getParameter("password")).thenReturn("Locked123");
        when(authService.login("locked", "Locked123"))
                .thenThrow(new IllegalStateException("Tài khoản đã bị khóa"));

        LoginServlet servlet = new LoginServlet(authService);
        servlet.doPost(req, resp);

        verify(req).setAttribute("error", "Tài khoản đã bị khóa");
        verify(req).getRequestDispatcher("/WEB-INF/views/login.jsp");
        verify(dispatcher).forward(req, resp);
    }

    @Test(groups = {"smoke", "regression"}, description = "TC_NG_05: RegisterServlet.doPost hợp lệ redirect /login?registered=true")
    public void testRegisterDoPostSuccess() throws Exception {
        when(req.getParameter("username")).thenReturn("new_staff");
        when(req.getParameter("email")).thenReturn("new_staff@clinic.vn");
        when(req.getParameter("password")).thenReturn("Pass123");
        when(req.getParameter("confirmPassword")).thenReturn("Pass123");

        RegisterServlet servlet = new RegisterServlet(authService);
        servlet.doPost(req, resp);

        verify(authService).register("new_staff", "new_staff@clinic.vn", "Pass123", "Pass123");
        verify(resp).sendRedirect("/login?registered=true");
    }

    @Test(groups = {"regression"}, description = "TC_NG_06: RegisterServlet.doPost không hợp lệ gán error và forward register.jsp")
    public void testRegisterDoPostInvalid() throws Exception {
        when(req.getParameter("username")).thenReturn("ab");
        when(req.getParameter("email")).thenReturn("bad");
        when(req.getParameter("password")).thenReturn("123");
        when(req.getParameter("confirmPassword")).thenReturn("123");
        when(authService.register("ab", "bad", "123", "123"))
                .thenThrow(new IllegalArgumentException("Tên đăng nhập không hợp lệ"));

        RegisterServlet servlet = new RegisterServlet(authService);
        servlet.doPost(req, resp);

        verify(req).setAttribute("error", "Tên đăng nhập không hợp lệ");
        verify(req).getRequestDispatcher("/WEB-INF/views/register.jsp");
        verify(dispatcher).forward(req, resp);
    }

    @Test(groups = {"smoke", "regression"}, description = "TC_NG_07: LogoutServlet.doGet hủy session và redirect /login")
    public void testLogoutDoGet() throws Exception {
        when(req.getSession(false)).thenReturn(session);

        LogoutServlet servlet = new LogoutServlet();
        servlet.doGet(req, resp);

        verify(session).invalidate();
        verify(resp).sendRedirect("/login");
    }
}

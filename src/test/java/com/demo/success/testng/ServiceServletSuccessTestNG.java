package com.demo.success.testng;

import com.demo.model.MedicalService;
import com.demo.model.User;
import com.demo.service.ClinicService;
import com.demo.servlet.ServiceServlet;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.util.List;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

public class ServiceServletSuccessTestNG {

    private ClinicService clinicService;
    private HttpServletRequest req;
    private HttpServletResponse resp;
    private HttpSession session;
    private RequestDispatcher dispatcher;

    @BeforeMethod(alwaysRun = true)
    public void setUp() {
        clinicService = mock(ClinicService.class);
        req = mock(HttpServletRequest.class);
        resp = mock(HttpServletResponse.class);
        session = mock(HttpSession.class);
        dispatcher = mock(RequestDispatcher.class);

        when(req.getContextPath()).thenReturn("");
        when(req.getRequestDispatcher(anyString())).thenReturn(dispatcher);
    }

    @Test(groups = {"smoke", "regression"}, description = "TC_NG_08: ServiceServlet.doGet khi chưa đăng nhập phải redirect /login (BR-SVC-01)")
    public void testServiceDoGetUnauthenticatedRedirectsLogin() throws Exception {
        when(req.getSession(false)).thenReturn(null);

        ServiceServlet servlet = new ServiceServlet(clinicService);
        servlet.doGet(req, resp);

        verify(resp).sendRedirect("/login");
        verifyNoInteractions(clinicService);
    }

    @Test(groups = {"regression"}, description = "TC_NG_09: ServiceServlet.doGet khi đã đăng nhập với keyword gọi search() và forward services.jsp")
    public void testServiceDoGetAuthenticatedWithSearch() throws Exception {
        User admin = new User(1, "admin", "admin@clinic.vn", "Admin123", "ADMIN", true);
        when(req.getSession(false)).thenReturn(session);
        when(session.getAttribute("currentUser")).thenReturn(admin);
        when(req.getParameter("keyword")).thenReturn("DV-001");
        when(clinicService.search("DV-001")).thenReturn(List.of(
                new MedicalService(1, "DV-001", "Khám Tổng Quát", 200_000, 50, "Nội tổng quát")
        ));

        ServiceServlet servlet = new ServiceServlet(clinicService);
        servlet.doGet(req, resp);

        verify(clinicService).search("DV-001");
        verify(req).getRequestDispatcher("/WEB-INF/views/services.jsp");
        verify(dispatcher).forward(req, resp);
    }

    @Test(groups = {"regression"}, description = "TC_NG_10: ServiceServlet.doPost tạo mới dịch vụ hợp lệ khi đã đăng nhập")
    public void testServiceDoPostCreateAuthenticated() throws Exception {
        User admin = new User(1, "admin", "admin@clinic.vn", "Admin123", "ADMIN", true);
        when(req.getSession(false)).thenReturn(session);
        when(session.getAttribute("currentUser")).thenReturn(admin);
        when(req.getParameter("action")).thenReturn("save");
        when(req.getParameter("id")).thenReturn("");
        when(req.getParameter("code")).thenReturn("DV-099");
        when(req.getParameter("name")).thenReturn("Đo Điện Tâm Đồ");
        when(req.getParameter("fee")).thenReturn("250000");
        when(req.getParameter("quota")).thenReturn("30");
        when(req.getParameter("department")).thenReturn("Tim mạch");

        ServiceServlet servlet = new ServiceServlet(clinicService);
        servlet.doPost(req, resp);

        verify(clinicService).create("DV-099", "Đo Điện Tâm Đồ", 250_000, 30, "Tim mạch");
        verify(req).setAttribute(eq("success"), anyString());
        verify(dispatcher).forward(req, resp);
    }
}

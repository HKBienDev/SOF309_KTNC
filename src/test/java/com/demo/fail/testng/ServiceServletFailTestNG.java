package com.demo.fail.testng;

import com.demo.service.ClinicService;
import com.demo.servlet.ServiceServlet;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

/**
 * Test phát hiện Seeded Bug #2 trong ServiceServlet.doPost() theo đặc tả BR-SVC-01:
 * Mọi thao tác GET và POST trên /services đều bắt buộc kiểm tra đã đăng nhập.
 * Nếu chưa đăng nhập -> phải chuyển hướng về /login và tuyệt đối không xóa/thêm/sửa dữ liệu.
 * Thực tế DEV: ServiceServlet.doPost() thiếu kiểm tra isAuthenticated(req) -> vẫn thực thi delete()!
 */
public class ServiceServletFailTestNG {

    private ClinicService clinicService;
    private HttpServletRequest req;
    private HttpServletResponse resp;
    private RequestDispatcher dispatcher;

    @BeforeMethod(alwaysRun = true)
    public void setUp() {
        clinicService = mock(ClinicService.class);
        req = mock(HttpServletRequest.class);
        resp = mock(HttpServletResponse.class);
        dispatcher = mock(RequestDispatcher.class);

        when(req.getContextPath()).thenReturn("");
        when(req.getRequestDispatcher(anyString())).thenReturn(dispatcher);
    }

    @Test(groups = {"regression"}, description = "TC_NG_11 [BUG #2]: ServiceServlet.doPost khi chưa đăng nhập phải redirect /login và không gọi delete() (BR-SVC-01)")
    public void testServiceDoPostUnauthenticatedMustRedirectAndNotDelete() throws Exception {
        when(req.getSession(false)).thenReturn(null);
        when(req.getParameter("action")).thenReturn("delete");
        when(req.getParameter("id")).thenReturn("1");

        ServiceServlet servlet = new ServiceServlet(clinicService);
        servlet.doPost(req, resp);

        // Theo BR-SVC-01: phải redirect /login và tuyệt đối không gọi clinicService.delete(1)
        // Thực tế DEV: gọi clinicService.delete(1) và forward services.jsp -> FAIL!
        verify(resp).sendRedirect("/login");
        verify(clinicService, never()).delete(anyInt());
    }
}

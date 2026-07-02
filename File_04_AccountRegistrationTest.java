package com.abc.ekyc;

import com.abc.ekyc.controller.AccountController;
import com.abc.ekyc.dto.RegisterRequest;
import com.abc.ekyc.dto.RegisterResponse;
import com.abc.ekyc.service.AccountService;
import com.abc.ekyc.service.impl.AccountServiceImpl;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.springframework.test.web.servlet.setup.MockMvcBuilders.standaloneSetup;

/**
 * Unit Test cho chức năng đăng ký mở tài khoản cơ bản eKYC.
 * Các test case kiểm tra cả tầng Service và Controller.
 */
public class AccountRegistrationTest {

    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * Kiểm tra service trả về thông tin tài khoản khi input hợp lệ.
     */
    @Test
    @DisplayName("Service - should_RegisterSuccessfully_When_RequestIsValid")
    void should_RegisterSuccessfully_When_RequestIsValid() {
        AccountService service = new AccountServiceImpl();

        RegisterRequest request = new RegisterRequest();
        request.fullName = "Nguyễn Văn An";
        request.phone = "0901234567";
        request.email = "an@example.com";
        request.citizenId = "001203000001";

        RegisterResponse response = service.register(request);

        assertNotNull(response);
        assertNotNull(response.accountId);
        assertNotNull(response.accountNumber);
        assertEquals("PENDING", response.status);
    }

    /**
     * Kiểm tra controller trả HTTP 200 khi request hợp lệ.
     */
    @Test
    @DisplayName("Controller - should_ReturnOk_When_RequestIsValid")
    void should_ReturnOk_When_RequestIsValid() throws Exception {
        AccountService mockService = Mockito.mock(AccountService.class);

        RegisterResponse response = new RegisterResponse();
        response.accountId = 1L;
        response.accountNumber = "970400000001";
        response.status = "PENDING";

        Mockito.when(mockService.register(any(RegisterRequest.class))).thenReturn(response);

        AccountController controller = new AccountController(mockService);
        MockMvc mockMvc = standaloneSetup(controller).build();

        RegisterRequest request = new RegisterRequest();
        request.fullName = "Trần Thị Mai";
        request.phone = "0987654321";
        request.email = "mai@example.com";
        request.citizenId = "079204012345";

        mockMvc.perform(post("/api/accounts/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accountId").value(1))
                .andExpect(jsonPath("$.accountNumber").value("970400000001"))
                .andExpect(jsonPath("$.status").value("PENDING"));
    }

    /**
     * Kiểm tra validation lỗi khi fullName rỗng.
     */
    @Test
    @DisplayName("Controller - should_ReturnBadRequest_When_FullNameIsBlank")
    void should_ReturnBadRequest_When_FullNameIsBlank() throws Exception {
        AccountService mockService = Mockito.mock(AccountService.class);
        AccountController controller = new AccountController(mockService);
        MockMvc mockMvc = standaloneSetup(controller).build();

        RegisterRequest request = validRequest();
        request.fullName = "";

        mockMvc.perform(post("/api/accounts/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    /**
     * Kiểm tra validation lỗi khi email sai định dạng.
     */
    @Test
    @DisplayName("Controller - should_ReturnBadRequest_When_EmailInvalid")
    void should_ReturnBadRequest_When_EmailInvalid() throws Exception {
        AccountService mockService = Mockito.mock(AccountService.class);
        AccountController controller = new AccountController(mockService);
        MockMvc mockMvc = standaloneSetup(controller).build();

        RegisterRequest request = validRequest();
        request.email = "invalid-email";

        mockMvc.perform(post("/api/accounts/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    /**
     * Kiểm tra validation lỗi khi citizenId không đủ 12 chữ số.
     */
    @Test
    @DisplayName("Controller - should_ReturnBadRequest_When_CitizenIdIsNot12Digits")
    void should_ReturnBadRequest_When_CitizenIdIsNot12Digits() throws Exception {
        AccountService mockService = Mockito.mock(AccountService.class);
        AccountController controller = new AccountController(mockService);
        MockMvc mockMvc = standaloneSetup(controller).build();

        RegisterRequest request = validRequest();
        request.citizenId = "12345";

        mockMvc.perform(post("/api/accounts/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    /**
     * Tạo request hợp lệ dùng chung cho các test validation.
     */
    private RegisterRequest validRequest() {
        RegisterRequest request = new RegisterRequest();
        request.fullName = "Nguyễn Văn An";
        request.phone = "0901234567";
        request.email = "an@example.com";
        request.citizenId = "001203000001";
        return request;
    }
}

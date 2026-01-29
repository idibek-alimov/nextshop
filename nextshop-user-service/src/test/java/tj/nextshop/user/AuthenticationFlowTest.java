//package tj.nextshop.user;
//
//import com.fasterxml.jackson.databind.ObjectMapper;
//import org.junit.jupiter.api.Test;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
//import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
//import org.springframework.boot.test.mock.mockito.MockBean;
//import org.springframework.http.MediaType;
//import org.springframework.test.web.servlet.MockMvc;
//import tj.nextshop.user.adapter.in.rest.AuthController;
//import tj.nextshop.user.adapter.in.rest.dto.SendOtpRequest;
//import tj.nextshop.user.adapter.in.rest.dto.VerifyOtpRequest;
//import tj.nextshop.user.application.port.in.AuthUseCase;
//
//import static org.mockito.ArgumentMatchers.any;
//import static org.mockito.Mockito.when;
//import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
//import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
//import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
//
//@WebMvcTest(AuthController.class)
//@AutoConfigureMockMvc(addFilters = false)
//class AuthenticationFlowTest {
//
//        @Autowired
//        private MockMvc mockMvc;
//
//        @Autowired
//        private ObjectMapper objectMapper;
//
//        @MockBean
//        private AuthUseCase authUseCase;
//
//        @Test
//        void shouldSendOtp() throws Exception {
//                SendOtpRequest request = new SendOtpRequest("1234567890");
//
//                mockMvc.perform(post("/auth/otp/send")
//                                .contentType(MediaType.APPLICATION_JSON)
//                                .content(objectMapper.writeValueAsString(request)))
//                                .andExpect(status().isOk());
//        }
//
//        @Test
//        void shouldVerifyOtpAndLogin() throws Exception {
//                VerifyOtpRequest request = new VerifyOtpRequest("1234567890", "123456");
//
//                AuthUseCase.TokenResponse tokenResponse = new AuthUseCase.TokenResponse(
//                                "access-token", "refresh-token", 3600L, "Bearer");
//
//                when(authUseCase.verifyOtp(any(AuthUseCase.VerifyOtpCommand.class)))
//                                .thenReturn(tokenResponse);
//
//                mockMvc.perform(post("/auth/otp/verify")
//                                .contentType(MediaType.APPLICATION_JSON)
//                                .content(objectMapper.writeValueAsString(request)))
//                                .andExpect(status().isOk());
//        }
//
//        @Test
//        void shouldRefreshToken() throws Exception {
//                // Arrange
//                String validRefreshToken = "valid-refresh-token";
//                AuthUseCase.TokenResponse tokenResponse = new AuthUseCase.TokenResponse(
//                                "new-access-token", "new-refresh-token", 3600L, "Bearer");
//
//                when(authUseCase.refreshToken(validRefreshToken))
//                                .thenReturn(tokenResponse);
//
//                // Act & Assert
//                mockMvc.perform(post("/auth/refresh")
//                                .param("refreshToken", validRefreshToken)
//                                .contentType(MediaType.APPLICATION_JSON))
//                                .andExpect(status().isOk())
//                                .andExpect(jsonPath("$.accessToken").value("new-access-token"))
//                                .andExpect(jsonPath("$.refreshToken").value("new-refresh-token"));
//        }
//}
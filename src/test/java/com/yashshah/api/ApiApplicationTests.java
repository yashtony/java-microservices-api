package com.yashshah.api;

import com.yashshah.api.model.User;
import com.yashshah.api.repository.UserRepository;
import com.yashshah.api.security.JwtUtil;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Set;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = {
    "spring.datasource.url=jdbc:h2:mem:testdb;DB_CLOSE_DELAY=-1",
    "spring.datasource.driver-class-name=org.h2.Driver",
    "spring.jpa.hibernate.ddl-auto=create-drop"
})
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class ApiApplicationTests {

    @Autowired MockMvc        mvc;
    @Autowired UserRepository userRepository;
    @Autowired PasswordEncoder passwordEncoder;
    @Autowired JwtUtil        jwtUtil;

    private static String userToken;
    private static String adminToken;

    @BeforeEach
    void setup() {
        // Seed test users if not present
        if (!userRepository.existsByUsername("testuser")) {
            userRepository.save(User.builder()
                    .username("testuser").email("user@test.com")
                    .password(passwordEncoder.encode("password123"))
                    .roles(Set.of("USER")).active(true).build());
        }
        if (!userRepository.existsByUsername("adminuser")) {
            userRepository.save(User.builder()
                    .username("adminuser").email("admin@test.com")
                    .password(passwordEncoder.encode("admin1234"))
                    .roles(Set.of("ADMIN", "USER")).active(true).build());
        }
    }

    // ─── Auth Tests ───────────────────────────────────────────────────────────

    @Test @Order(1)
    void testRegisterNewUser() throws Exception {
        mvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {"username":"newuser","email":"new@test.com","password":"secure123"}
                        """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.accessToken").exists())
                .andExpect(jsonPath("$.username").value("newuser"));
    }

    @Test @Order(2)
    void testRegisterDuplicateUsernameFails() throws Exception {
        mvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {"username":"testuser","email":"other@test.com","password":"password123"}
                        """))
                .andExpect(status().isBadRequest());
    }

    @Test @Order(3)
    void testLoginSuccess() throws Exception {
        var result = mvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {"username":"testuser","password":"password123"}
                        """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").exists())
                .andReturn();

        String body = result.getResponse().getContentAsString();
        userToken = body.replaceAll(".*\"accessToken\":\"([^\"]+)\".*", "$1");
    }

    @Test @Order(4)
    void testLoginAdminSuccess() throws Exception {
        var result = mvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {"username":"adminuser","password":"admin1234"}
                        """))
                .andExpect(status().isOk())
                .andReturn();

        String body = result.getResponse().getContentAsString();
        adminToken = body.replaceAll(".*\"accessToken\":\"([^\"]+)\".*", "$1");
    }

    @Test @Order(5)
    void testLoginInvalidPasswordFails() throws Exception {
        mvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {"username":"testuser","password":"wrongpassword"}
                        """))
                .andExpect(status().isUnauthorized());
    }

    // ─── Product Tests ────────────────────────────────────────────────────────

    @Test @Order(6)
    void testListProductsPublic() throws Exception {
        mvc.perform(get("/api/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray());
    }

    @Test @Order(7)
    void testCreateProductRequiresAuth() throws Exception {
        mvc.perform(post("/api/products/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {"name":"Test Product","price":9.99,"stock":100}
                        """))
                .andExpect(status().isForbidden());
    }

    @Test @Order(8)
    void testCreateProductAsAdmin() throws Exception {
        if (adminToken == null) testLoginAdminSuccess();
        mvc.perform(post("/api/products/create")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {"name":"Admin Product","price":29.99,"stock":50,"category":"Electronics"}
                        """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Admin Product"))
                .andExpect(jsonPath("$.price").value(29.99));
    }

    @Test @Order(9)
    void testCreateProductAsUserFails() throws Exception {
        if (userToken == null) testLoginSuccess();
        mvc.perform(post("/api/products/create")
                        .header("Authorization", "Bearer " + userToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {"name":"User Product","price":9.99,"stock":10}
                        """))
                .andExpect(status().isForbidden());
    }

    @Test @Order(10)
    void testSearchProducts() throws Exception {
        mvc.perform(get("/api/products/search?keyword=Admin"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray());
    }

    @Test @Order(11)
    void testAdminStatsRequiresAdminRole() throws Exception {
        if (adminToken == null) testLoginAdminSuccess();
        mvc.perform(get("/api/products/admin/stats")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalProducts").exists());
    }

    @Test @Order(12)
    void testAdminStatsBlockedForUser() throws Exception {
        if (userToken == null) testLoginSuccess();
        mvc.perform(get("/api/products/admin/stats")
                        .header("Authorization", "Bearer " + userToken))
                .andExpect(status().isForbidden());
    }

    @Test @Order(13)
    void testDeleteRequiresAdminRole() throws Exception {
        if (userToken == null) testLoginSuccess();
        mvc.perform(delete("/api/products/delete/1")
                        .header("Authorization", "Bearer " + userToken))
                .andExpect(status().isForbidden());
    }

    // ─── JWT Unit Tests ───────────────────────────────────────────────────────

    @Test @Order(14)
    void testJwtGenerationAndValidation() {
        var userDetails = org.springframework.security.core.userdetails.User
                .withUsername("jwtuser")
                .password("pass")
                .roles("USER")
                .build();

        String token = jwtUtil.generateToken(userDetails);
        Assertions.assertNotNull(token);
        Assertions.assertEquals("jwtuser", jwtUtil.extractUsername(token));
        Assertions.assertTrue(jwtUtil.isTokenValid(token, userDetails));
        Assertions.assertFalse(jwtUtil.isTokenExpired(token));
    }

    @Test @Order(15)
    void testJwtInvalidTokenRejected() {
        var userDetails = org.springframework.security.core.userdetails.User
                .withUsername("jwtuser").password("pass").roles("USER").build();
        Assertions.assertThrows(Exception.class, () ->
                jwtUtil.isTokenValid("invalid.token.here", userDetails));
    }
}

package com.yashshah.api.dto;

import jakarta.validation.constraints.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Set;

// ─── Auth DTOs ────────────────────────────────────────────────────────────────

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
class RegisterRequest {
    @NotBlank @Size(min = 3, max = 50)
    public String username;

    @NotBlank @Email
    public String email;

    @NotBlank @Size(min = 8, max = 100)
    public String password;
}

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
class LoginRequest {
    @NotBlank public String username;
    @NotBlank public String password;
}

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
class AuthResponse {
    public String accessToken;
    public String tokenType = "Bearer";
    public Long   userId;
    public String username;
    public Set<String> roles;
}

// ─── User DTOs ────────────────────────────────────────────────────────────────

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
class UserResponse {
    public Long          id;
    public String        username;
    public String        email;
    public Set<String>   roles;
    public boolean       active;
    public LocalDateTime createdAt;
}

// ─── Product DTOs ─────────────────────────────────────────────────────────────

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
class ProductRequest {
    @NotBlank @Size(max = 200)
    public String name;

    @Size(max = 1000)
    public String description;

    @NotNull @DecimalMin("0.01")
    public BigDecimal price;

    @NotNull @Min(0)
    public Integer stock;

    @Size(max = 100)
    public String category;
}

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
class ProductResponse {
    public Long       id;
    public String     name;
    public String     description;
    public BigDecimal price;
    public Integer    stock;
    public String     category;
    public boolean    active;
    public LocalDateTime createdAt;
}

// ─── Pagination ───────────────────────────────────────────────────────────────

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
class PagedResponse<T> {
    public java.util.List<T> content;
    public int  page;
    public int  size;
    public long totalElements;
    public int  totalPages;
    public boolean last;
}

// ─── Error ────────────────────────────────────────────────────────────────────

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
class ErrorResponse {
    public int    status;
    public String error;
    public String message;
    public LocalDateTime timestamp;
}

// Export all
public class Dtos {
    public static Class<RegisterRequest> registerRequest = RegisterRequest.class;
    public static Class<LoginRequest>    loginRequest    = LoginRequest.class;
    public static Class<AuthResponse>    authResponse    = AuthResponse.class;
    public static Class<UserResponse>    userResponse    = UserResponse.class;
    public static Class<ProductRequest>  productRequest  = ProductRequest.class;
    public static Class<ProductResponse> productResponse = ProductResponse.class;
    public static Class<ErrorResponse>   errorResponse   = ErrorResponse.class;

    // Re-export for direct use
    public static RegisterRequest newRegisterRequest() { return new RegisterRequest(); }
    public static LoginRequest    newLoginRequest()    { return new LoginRequest(); }
    public static AuthResponse    newAuthResponse()    { return new AuthResponse(); }
    public static ProductRequest  newProductRequest()  { return new ProductRequest(); }
    public static ProductResponse newProductResponse() { return new ProductResponse(); }
    public static ErrorResponse   newErrorResponse()   { return new ErrorResponse(); }
}

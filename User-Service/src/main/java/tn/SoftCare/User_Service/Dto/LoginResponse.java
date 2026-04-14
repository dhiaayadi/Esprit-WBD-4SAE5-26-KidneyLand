package tn.SoftCare.User_Service.Dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class LoginResponse {
    private Long id;
    private String username;
    private String email;
    private String role;
    
    @JsonProperty("accessToken")
    private String accessToken;
    
    @JsonProperty("tokenType")
    private String tokenType;
}

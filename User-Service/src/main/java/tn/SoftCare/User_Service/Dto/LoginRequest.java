package tn.SoftCare.User_Service.Dto;

import lombok.Data;

@Data
public class LoginRequest {
    private String email;
    private String password;
}

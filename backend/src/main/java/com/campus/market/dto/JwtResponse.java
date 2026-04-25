package com.campus.market.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class JwtResponse {
    private String token;
    private String type = "Bearer";
    private Long id;
    private String username;
    private String nickname;
    private String email;
    private String avatar;

    public JwtResponse(String token, Long id, String username, String nickname, String email, String avatar) {
        this.token = token;
        this.id = id;
        this.username = username;
        this.nickname = nickname;
        this.email = email;
        this.avatar = avatar;
    }
}

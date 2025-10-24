package edu.sm.app.dto;


import lombok.*;

import java.time.LocalDateTime;

@AllArgsConstructor
@NoArgsConstructor
@ToString
@Getter
@Setter
@Builder
public class Users {
    private String userId;
    private String userPwd;
    private String userName;
    private LocalDateTime userRegdate;
    private LocalDateTime userUpdate;
}
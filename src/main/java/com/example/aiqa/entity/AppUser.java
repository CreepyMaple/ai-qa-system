package com.example.aiqa.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@TableName("ai_user")
@EqualsAndHashCode(callSuper = true)
public class AppUser extends BaseEntity {
    private Long id;
    private String username;
    private String password;
    private String nickname;
    private Integer status;
}

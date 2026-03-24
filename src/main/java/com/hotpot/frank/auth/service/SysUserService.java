package com.hotpot.frank.auth.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hotpot.frank.auth.dto.LoginDTO;
import com.hotpot.frank.auth.dto.RegisterDTO;
import com.hotpot.frank.auth.entity.SysUser;
import com.hotpot.frank.auth.vo.LoginVO;
import com.hotpot.frank.auth.vo.UserInfoVO;

import java.util.List;

public interface SysUserService extends IService<SysUser> {

    SysUser getByUsername(String username);

    SysUser getByEmail(String email);

    SysUser getByPhone(String phone);

    LoginVO login(LoginDTO loginDTO);

    void register(RegisterDTO registerDTO);

    UserInfoVO getUserInfo(Long userId);

    List<String> getRolesByUserId(Long userId);

    List<String> getPermissionsByUserId(Long userId);

    void logout(String token);

    LoginVO refreshToken(String refreshToken);
}

package com.food.service;

import com.food.domain.dto.LoginDTO;
import com.food.domain.dto.RegisterDTO;
import com.food.domain.vo.LoginVO;
import com.food.result.Result;

public interface LoginService {
    Result<LoginVO> login(LoginDTO loginDTO);

    void register(RegisterDTO registerDTO);
}

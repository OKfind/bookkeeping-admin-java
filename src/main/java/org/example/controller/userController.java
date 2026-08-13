package org.example.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.example.pojo.Result;
import org.example.pojo.dto.User.LoginDTO;
import org.example.pojo.dto.User.UpdateUserDTO;
import org.example.pojo.dto.User.UpdateUserPwdDTO;
import org.example.pojo.entity.User;
import org.example.service.userService;
import org.example.utils.AliOssUtil;
import org.example.vo.UserVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * @author : XR
 * @date :2026/7/1 09:10
 * @description :TODO
 */
@RestController
@RequestMapping("/user")
@Tag(name = "用户信息接口", description = "登录、注册、获取用户基本信息等")
public class userController {
    @Autowired
    private userService userService;

    @Autowired
    private AliOssUtil aliOssUtil;

    // 注册用户
    @Operation(summary = "注册用户")
    @PostMapping("/register")
    public Result registerUser(@Valid @RequestBody LoginDTO loginDTO) {
        userService.register(loginDTO.getUsername(), loginDTO.getPassword());
        return Result.success();
    }

    // 登录
    @Operation(summary = "用户登录")
    @PostMapping("/login")
    public Result<Map<String,Object>> loginUser(@Valid @RequestBody LoginDTO loginDTO) {
        String token = userService.login(loginDTO.getUsername(), loginDTO.getPassword());
        Map<String, Object> data = new HashMap<>();
        data.put("token",token);
        return Result.success(data);
    }

    // 获取用户基本信息
    @Operation(summary = "获取当前登录用户基本信息")
    @GetMapping
    public Result<UserVo> getUserInfo(@RequestHeader("Authorization") String token) {
        UserVo user = userService.getUserInfo(token);
        return Result.success(user);
    }

    // 编辑用户基本信息
    @Operation(summary = "编辑用户基本信息")
    @PutMapping
    public Result updateUserInfo(@Valid @RequestBody UpdateUserDTO updateUserDTO) {
        String userPic = updateUserDTO.getUserPic();
        if (StringUtils.hasText(userPic) && userPic.startsWith("data:")) {
            userPic = aliOssUtil.uploadFile(userPic, (String) null);
        }
        userService.updateUserInfo(updateUserDTO.getId(), updateUserDTO.getUsername(), updateUserDTO.getNickname(),
                updateUserDTO.getEmail(), updateUserDTO.getPhone(), userPic);
        return Result.success();
    }

    // 删除用户
    @Operation(summary = "逻辑删除用户")
    @DeleteMapping
    public Result deleteUser(@RequestParam Integer id) {
        userService.delUser(id);
        return Result.success();
    }

    // 更新用户密码
    @Operation(summary = "更新用户密码")
    @PutMapping("/updatePwd")
    public Result updatePwd(@RequestBody UpdateUserPwdDTO updateUserPwdDTO,
            @RequestHeader("Authorization") String token) {
        userService.updatePwd(updateUserPwdDTO.getOldPwd(), updateUserPwdDTO.getNewPwd(), updateUserPwdDTO.getRePwd(),
                updateUserPwdDTO.getId(), token);
        return Result.success();
    }

    // 更换用户头像
    @Operation(summary = "更换用户头像")
    @PatchMapping("/updateAvatar")
    public Result updateUserAvatar(Integer id,@RequestParam("file") MultipartFile file) throws IOException {
        // 获取文件的名称
        String originFileName = file.getOriginalFilename();
        // 避免上传同一个文件导致名称一样而上传不成功的问题
        String fileName = UUID.randomUUID()+originFileName.substring(originFileName.lastIndexOf("."));
        String url = aliOssUtil.uploadFile(fileName,file.getInputStream());
        userService.updateUserAvatar(id,url);
        return Result.success();
    }
}

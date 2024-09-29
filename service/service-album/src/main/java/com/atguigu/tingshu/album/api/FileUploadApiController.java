package com.atguigu.tingshu.album.api;

import com.atguigu.tingshu.album.service.FileUploadService;
import com.atguigu.tingshu.common.result.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@Tag(name = "上传管理接口")
@RestController
@RequiredArgsConstructor
@RequestMapping("api/album")
public class FileUploadApiController {

    private final FileUploadService fileUploadService;

    /**
     * 文件上传
     * @return
     */
    @Operation(summary = "上传文件")
    @PostMapping("/fileUpload")
    public Result<String> fileUploadImage(MultipartFile file) {
        String url = fileUploadService.uploadImage(file);
        return Result.ok(url);
    }




}

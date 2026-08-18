package com.example.elderlycare.controller.web.institution;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.example.elderlycare.dto.response.BaseResponse;
import com.example.elderlycare.entity.ResElderFile;
import com.example.elderlycare.service.ResElderFileService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 机构端（WEB）— 老人档案管理（文件上传/查询/删除）
 */
@RestController
@RequestMapping("/web/institution/elder-archive")
public class ElderArchiveController {

    @Autowired
    private ResElderFileService elderFileService;

    /** 文件存储允许的类型 */
    private static final String ALLOW_TYPES = ".jpg,.jpeg,.png,.gif,.webp,.pdf,.doc,.docx";

    /**
     * 查询某老人已上传的全部档案文件
     */
    @GetMapping("/list")
    public BaseResponse<List<ResElderFile>> list(@RequestParam("elderlyId") Long elderlyId) {
        QueryWrapper<ResElderFile> qw = new QueryWrapper<>();
        qw.eq("elderly_id", elderlyId);
        qw.orderByAsc("doc_key");
        qw.orderByDesc("uploaded_at");
        return BaseResponse.success(elderFileService.list(qw));
    }

    /**
     * 上传档案文件并落库
     */
    @PostMapping("/upload")
    public BaseResponse<ResElderFile> upload(
            @RequestParam("file") MultipartFile file,
            @RequestParam("elderlyId") Long elderlyId,
            @RequestParam("docKey") String docKey) {
        if (file.isEmpty()) {
            return BaseResponse.error(400, "文件不能为空");
        }
        String originalName = file.getOriginalFilename();
        if (originalName == null || originalName.lastIndexOf(".") < 0) {
            return BaseResponse.error(400, "文件名不合法");
        }
        String ext = originalName.substring(originalName.lastIndexOf(".")).toLowerCase();
        if (!ALLOW_TYPES.contains(ext)) {
            return BaseResponse.error(400, "仅支持 jpg/png/gif/webp/pdf/doc/docx 格式");
        }

        String uploadDir = System.getProperty("user.dir") + "/uploads/";
        File dir = new File(uploadDir);
        if (!dir.exists()) dir.mkdirs();
        String storedName = System.currentTimeMillis() + "_" + (int) (Math.random() * 10000) + ext;
        try {
            file.transferTo(new File(uploadDir + storedName));
        } catch (IOException e) {
            return BaseResponse.error(500, "文件保存失败");
        }

        ResElderFile record = new ResElderFile();
        record.setElderlyId(elderlyId);
        record.setDocKey(docKey);
        record.setFileName(originalName);
        record.setFileUrl("/uploads/" + storedName);
        record.setUploadedAt(LocalDateTime.now());
        record.setDeleted(0);
        elderFileService.save(record);

        return BaseResponse.success(record);
    }

    /**
     * 删除档案文件（逻辑删除）
     */
    @DeleteMapping("/{id}")
    public BaseResponse<Boolean> delete(@PathVariable("id") Long id) {
        return BaseResponse.success(elderFileService.removeById(id));
    }
}

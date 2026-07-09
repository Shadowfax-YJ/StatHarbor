package org.yituliu.controller;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.yituliu.common.utils.Result;
import org.yituliu.entity.dto.UniversalDataDTO;
import org.yituliu.service.UniversalDataService;



@RestController

public class UniversalDataCollectionController {
    private final UniversalDataService universalDataService;

    public UniversalDataCollectionController(UniversalDataService universalDataService) {
        this.universalDataService = universalDataService;
    }
    /**
     * 上传通用数据  Stat Harbor Upload
     * @return
     */
    @PostMapping("/v1/records")
    public Result<String> uploadUniversalDataCollection(@RequestBody UniversalDataDTO universalDataDTO) {
        universalDataService.uploadUniversalDataCollection(universalDataDTO);
        return Result.success("上传成功");
    }

    /**
     * 写入项目凭证到Redis
     * @return
     */
    @PostMapping("/v1/set-key")
    public Result<String> setKey() {
        universalDataService.loadProjectCredentialsToRedis();
        return Result.success("写入key成功");
    }
}

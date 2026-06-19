package com.qidian.reading.feign;

import com.qidian.common.dto.NovelDTO;
import com.qidian.common.dto.Result;
import com.qidian.common.entity.Chapter;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import java.util.List;

@FeignClient(name = "novel-service-novel", path = "/api/novel")
public interface NovelFeignClient {
    @GetMapping("/detail/{id}")
    Result<NovelDTO> detail(@PathVariable("id") Long id);

    @GetMapping("/chapters/{novelId}")
    Result<List<Chapter>> chapters(@PathVariable("novelId") Long novelId);
}

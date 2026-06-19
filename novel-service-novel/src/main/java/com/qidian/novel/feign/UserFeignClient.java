package com.qidian.novel.feign;

import com.qidian.common.dto.Result;
import com.qidian.common.dto.UserVO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = "novel-service-user", path = "/api/user")
public interface UserFeignClient {
    @GetMapping("/info/{id}")
    Result<UserVO> info(@PathVariable("id") Long id);

    @PostMapping("/balance/deduct")
    Result<?> deductBalance(@RequestParam("userId") Long userId, @RequestParam("amount") Integer amount);
}

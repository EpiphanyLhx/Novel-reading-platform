package com.qidian.reading.controller;

import com.qidian.common.constant.AuthConstant;
import com.qidian.common.dto.*;
import com.qidian.common.utils.JwtUtils;
import com.qidian.reading.service.ReadingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/reading")
public class ReadingController {
    @Autowired
    private ReadingService readingService;

    private Long getUserId(String token) {
        return JwtUtils.getUserId(token.replace(AuthConstant.TOKEN_PREFIX, ""));
    }

    @PostMapping("/bookshelf/add/{novelId}")
    public Result<?> addToBookshelf(@RequestHeader(AuthConstant.TOKEN_HEADER) String token,
                                     @PathVariable Long novelId) {
        readingService.addToBookshelf(getUserId(token), novelId);
        return Result.ok();
    }

    @DeleteMapping("/bookshelf/remove/{novelId}")
    public Result<?> removeFromBookshelf(@RequestHeader(AuthConstant.TOKEN_HEADER) String token,
                                          @PathVariable Long novelId) {
        readingService.removeFromBookshelf(getUserId(token), novelId);
        return Result.ok();
    }

    @GetMapping("/bookshelf/check/{novelId}")
    public Result<Boolean> checkBookshelf(@RequestHeader(AuthConstant.TOKEN_HEADER) String token,
                                           @PathVariable Long novelId) {
        return Result.ok(readingService.isInBookshelf(getUserId(token), novelId));
    }

    @GetMapping("/bookshelf")
    public Result<PageResult<ReadingRecordDTO>> bookshelf(
            @RequestHeader(AuthConstant.TOKEN_HEADER) String token,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size) {
        return Result.ok(readingService.getBookshelf(getUserId(token), page, size));
    }

    @PostMapping("/record")
    public Result<?> saveRecord(@RequestHeader(AuthConstant.TOKEN_HEADER) String token,
                                 @RequestBody ReadingRecordDTO dto) {
        readingService.saveReadingRecord(getUserId(token), dto.getNovelId(),
                dto.getChapterId(), dto.getPosition());
        return Result.ok();
    }

    @GetMapping("/history")
    public Result<PageResult<ReadingRecordDTO>> history(
            @RequestHeader(AuthConstant.TOKEN_HEADER) String token,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size) {
        return Result.ok(readingService.getReadingHistory(getUserId(token), page, size));
    }

    @GetMapping("/latest/{novelId}")
    public Result<ReadingRecordDTO> latest(@RequestHeader(AuthConstant.TOKEN_HEADER) String token,
                                            @PathVariable Long novelId) {
        return Result.ok(readingService.getLatestReadingRecord(getUserId(token), novelId));
    }
}

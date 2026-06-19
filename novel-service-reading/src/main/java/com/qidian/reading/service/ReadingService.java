package com.qidian.reading.service;

import com.qidian.common.dto.PageResult;
import com.qidian.common.dto.ReadingRecordDTO;

public interface ReadingService {
    void addToBookshelf(Long userId, Long novelId);
    void removeFromBookshelf(Long userId, Long novelId);
    boolean isInBookshelf(Long userId, Long novelId);
    PageResult<ReadingRecordDTO> getBookshelf(Long userId, int page, int size);
    void saveReadingRecord(Long userId, Long novelId, Long chapterId, Integer position);
    PageResult<ReadingRecordDTO> getReadingHistory(Long userId, int page, int size);
    ReadingRecordDTO getLatestReadingRecord(Long userId, Long novelId);
}

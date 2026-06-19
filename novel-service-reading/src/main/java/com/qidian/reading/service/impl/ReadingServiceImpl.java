package com.qidian.reading.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.qidian.common.dto.*;
import com.qidian.common.entity.Bookshelf;
import com.qidian.common.entity.Chapter;
import com.qidian.common.entity.Novel;
import com.qidian.common.entity.ReadingRecord;
import com.qidian.common.exception.BizException;
import com.qidian.reading.feign.NovelFeignClient;
import com.qidian.reading.mapper.BookshelfMapper;
import com.qidian.reading.mapper.ReadingRecordMapper;
import com.qidian.reading.service.ReadingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ReadingServiceImpl implements ReadingService {

    @Autowired
    private BookshelfMapper bookshelfMapper;
    @Autowired
    private ReadingRecordMapper readingRecordMapper;
    @Autowired
    private NovelFeignClient novelFeignClient;

    @Override
    @Transactional
    public void addToBookshelf(Long userId, Long novelId) {
        long count = bookshelfMapper.selectCount(
                new LambdaQueryWrapper<Bookshelf>()
                        .eq(Bookshelf::getUserId, userId)
                        .eq(Bookshelf::getNovelId, novelId));
        if (count > 0) {
            throw new BizException(400, "已在书架中");
        }
        Bookshelf b = new Bookshelf();
        b.setUserId(userId);
        b.setNovelId(novelId);
        bookshelfMapper.insert(b);
    }

    @Override
    public void removeFromBookshelf(Long userId, Long novelId) {
        bookshelfMapper.delete(new LambdaQueryWrapper<Bookshelf>()
                .eq(Bookshelf::getUserId, userId)
                .eq(Bookshelf::getNovelId, novelId));
    }

    @Override
    public boolean isInBookshelf(Long userId, Long novelId) {
        return bookshelfMapper.selectCount(
                new LambdaQueryWrapper<Bookshelf>()
                        .eq(Bookshelf::getUserId, userId)
                        .eq(Bookshelf::getNovelId, novelId)) > 0;
    }

    @Override
    public PageResult<ReadingRecordDTO> getBookshelf(Long userId, int page, int size) {
        Page<Bookshelf> bp = new Page<>(page, size);
        LambdaQueryWrapper<Bookshelf> wrapper = new LambdaQueryWrapper<Bookshelf>()
                .eq(Bookshelf::getUserId, userId)
                .orderByDesc(Bookshelf::getAddTime);
        bookshelfMapper.selectPage(bp, wrapper);

        List<ReadingRecordDTO> records = bp.getRecords().stream().map(b -> {
            ReadingRecordDTO dto = new ReadingRecordDTO();
            dto.setNovelId(b.getNovelId());
            try {
                Result<NovelDTO> nr = novelFeignClient.detail(b.getNovelId());
                if (nr != null && nr.getData() != null) {
                    dto.setNovelTitle(nr.getData().getTitle());
                    dto.setNovelCover(nr.getData().getCover());
                }
            } catch (Exception ignored) {}
            // latest reading record
            ReadingRecord rr = readingRecordMapper.selectOne(
                    new LambdaQueryWrapper<ReadingRecord>()
                            .eq(ReadingRecord::getUserId, userId)
                            .eq(ReadingRecord::getNovelId, b.getNovelId())
                            .orderByDesc(ReadingRecord::getReadTime)
                            .last("LIMIT 1"));
            if (rr != null) {
                dto.setChapterId(rr.getChapterId());
                dto.setReadTime(rr.getReadTime());
            }
            return dto;
        }).collect(Collectors.toList());

        return PageResult.of(bp.getTotal(), bp.getCurrent(), bp.getSize(), records);
    }

    @Override
    public void saveReadingRecord(Long userId, Long novelId, Long chapterId, Integer position) {
        ReadingRecord record = new ReadingRecord();
        record.setUserId(userId);
        record.setNovelId(novelId);
        record.setChapterId(chapterId);
        record.setPosition(position);
        readingRecordMapper.insert(record);
    }

    @Override
    public PageResult<ReadingRecordDTO> getReadingHistory(Long userId, int page, int size) {
        Page<ReadingRecord> rp = new Page<>(page, size);
        LambdaQueryWrapper<ReadingRecord> wrapper = new LambdaQueryWrapper<ReadingRecord>()
                .eq(ReadingRecord::getUserId, userId)
                .orderByDesc(ReadingRecord::getReadTime);
        readingRecordMapper.selectPage(rp, wrapper);

        List<ReadingRecordDTO> dtos = rp.getRecords().stream().map(r -> {
            ReadingRecordDTO dto = new ReadingRecordDTO();
            dto.setId(r.getId());
            dto.setNovelId(r.getNovelId());
            dto.setChapterId(r.getChapterId());
            dto.setPosition(r.getPosition());
            dto.setReadTime(r.getReadTime());
            try {
                Result<NovelDTO> nr = novelFeignClient.detail(r.getNovelId());
                if (nr != null && nr.getData() != null) {
                    dto.setNovelTitle(nr.getData().getTitle());
                    dto.setNovelCover(nr.getData().getCover());
                }
            } catch (Exception ignored) {}
            try {
                Result<List<Chapter>> cr = novelFeignClient.chapters(r.getNovelId());
                if (cr != null && cr.getData() != null) {
                    cr.getData().stream()
                            .filter(c -> c.getId().equals(r.getChapterId()))
                            .findFirst()
                            .ifPresent(c -> {
                                dto.setChapterTitle(c.getTitle());
                                dto.setChapterNo(c.getChapterNo());
                            });
                }
            } catch (Exception ignored) {}
            return dto;
        }).collect(Collectors.toList());

        return PageResult.of(rp.getTotal(), rp.getCurrent(), rp.getSize(), dtos);
    }

    @Override
    public ReadingRecordDTO getLatestReadingRecord(Long userId, Long novelId) {
        ReadingRecord rr = readingRecordMapper.selectOne(
                new LambdaQueryWrapper<ReadingRecord>()
                        .eq(ReadingRecord::getUserId, userId)
                        .eq(ReadingRecord::getNovelId, novelId)
                        .orderByDesc(ReadingRecord::getReadTime)
                        .last("LIMIT 1"));
        if (rr == null) return null;
        ReadingRecordDTO dto = new ReadingRecordDTO();
        dto.setNovelId(rr.getNovelId());
        dto.setChapterId(rr.getChapterId());
        dto.setPosition(rr.getPosition());
        dto.setReadTime(rr.getReadTime());
        return dto;
    }
}

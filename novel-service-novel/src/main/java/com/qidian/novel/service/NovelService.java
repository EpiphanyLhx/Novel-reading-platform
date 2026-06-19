package com.qidian.novel.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.qidian.common.dto.*;
import com.qidian.common.entity.Category;
import com.qidian.common.entity.Chapter;
import com.qidian.common.entity.Novel;
import java.util.List;

public interface NovelService extends IService<Novel> {
    PageResult<NovelDTO> homePage(int page, int size);
    PageResult<NovelDTO> listByCategory(Long categoryId, int page, int size);
    NovelDTO getNovelDetail(Long novelId);
    List<Chapter> getChapterList(Long novelId);
    ChapterDTO getChapterContent(Long novelId, Long chapterId);
    ChapterDTO getChapterContent(Long novelId, Long chapterId, Long userId);
    List<Category> getAllCategories();
    List<NovelDTO> listByAuthor(Long authorId);

    Novel createNovel(Novel novel, Long authorId);
    Chapter addChapter(Chapter chapter);
    void updateChapter(Long id, Chapter chapter);
    void deleteChapter(Long id);
    List<NovelDTO> search(String keyword, int page, int size);
    void incrementClick(Long novelId);

    void purchaseChapter(Long userId, Long chapterId);

    void deleteNovel(Long novelId);

    PageResult<NovelDTO> listAllNovels(int page, int size);
}

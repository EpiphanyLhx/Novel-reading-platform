package com.qidian.novel.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.qidian.common.constant.AuthConstant;
import com.qidian.common.dto.*;
import com.qidian.common.entity.Category;
import com.qidian.common.entity.Chapter;
import com.qidian.common.entity.Novel;
import com.qidian.common.exception.BizException;
import com.qidian.novel.feign.UserFeignClient;
import com.qidian.novel.mapper.PurchaseMapper;
import com.qidian.novel.mapper.CategoryMapper;
import com.qidian.common.entity.Purchase;
import com.qidian.novel.mapper.PurchaseMapper;
import com.qidian.novel.mapper.ChapterMapper;
import com.qidian.novel.mapper.NovelMapper;
import com.qidian.novel.service.NovelService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class NovelServiceImpl extends ServiceImpl<NovelMapper, Novel> implements NovelService {

    @Autowired
    private ChapterMapper chapterMapper;
    @Autowired
    private CategoryMapper categoryMapper;
    @Autowired
    private UserFeignClient userFeignClient;
    @Autowired
    private PurchaseMapper purchaseMapper;

    @Override
    public PageResult<NovelDTO> homePage(int page, int size) {
        Page<Novel> novelPage = new Page<>(page, size);
        LambdaQueryWrapper<Novel> wrapper = new LambdaQueryWrapper<Novel>()
                .orderByDesc(Novel::getUpdateTime);
        this.page(novelPage, wrapper);
        return buildNovelPageResult(novelPage);
    }

    @Override
    public PageResult<NovelDTO> listByCategory(Long categoryId, int page, int size) {
        Page<Novel> novelPage = new Page<>(page, size);
        LambdaQueryWrapper<Novel> wrapper = new LambdaQueryWrapper<Novel>()
                .eq(Novel::getCategoryId, categoryId)
                .orderByDesc(Novel::getUpdateTime);
        this.page(novelPage, wrapper);
        return buildNovelPageResult(novelPage);
    }

    @Override
    public NovelDTO getNovelDetail(Long novelId) {
        Novel novel = this.getById(novelId);
        if (novel == null) {
            throw new BizException(404, "小说不存在");
        }
        NovelDTO dto = convertToDTO(novel);
        long chapterCount = chapterMapper.selectCount(
                new LambdaQueryWrapper<Chapter>().eq(Chapter::getNovelId, novelId));
        dto.setChapterCount((int) chapterCount);
        Chapter latest = chapterMapper.selectOne(
                new LambdaQueryWrapper<Chapter>()
                        .eq(Chapter::getNovelId, novelId)
                        .orderByDesc(Chapter::getChapterNo)
                        .last("LIMIT 1"));
        if (latest != null) {
            dto.setLatestChapterTitle(latest.getTitle());
        }
        return dto;
    }

    @Override
    public List<Chapter> getChapterList(Long novelId) {
        return chapterMapper.selectList(
                new LambdaQueryWrapper<Chapter>()
                        .eq(Chapter::getNovelId, novelId)
                        .orderByAsc(Chapter::getChapterNo));
    }

    @Override
    public ChapterDTO getChapterContent(Long novelId, Long chapterId) {
        Chapter chapter = chapterMapper.selectById(chapterId);
        if (chapter == null || !chapter.getNovelId().equals(novelId)) {
            throw new BizException(404, "章节不存在");
        }
        ChapterDTO dto = new ChapterDTO();
        dto.setId(chapter.getId());
        dto.setNovelId(chapter.getNovelId());
        dto.setTitle(chapter.getTitle());
        dto.setContent(chapter.getContent());
        dto.setChapterNo(chapter.getChapterNo());
        dto.setWordCount(chapter.getWordCount());
        dto.setPrice(chapter.getPrice() != null ? chapter.getPrice() : 0);
        dto.setPurchased(true);
        dto.setCreateTime(chapter.getCreateTime());

        Chapter prev = chapterMapper.selectOne(
                new LambdaQueryWrapper<Chapter>()
                        .eq(Chapter::getNovelId, novelId)
                        .lt(Chapter::getChapterNo, chapter.getChapterNo())
                        .orderByDesc(Chapter::getChapterNo)
                        .last("LIMIT 1"));
        Chapter next = chapterMapper.selectOne(
                new LambdaQueryWrapper<Chapter>()
                        .eq(Chapter::getNovelId, novelId)
                        .gt(Chapter::getChapterNo, chapter.getChapterNo())
                        .orderByAsc(Chapter::getChapterNo)
                        .last("LIMIT 1"));
        dto.setHasPrev(prev != null);
        dto.setHasNext(next != null);
        dto.setPrevChapterId(prev != null ? prev.getId() : null);
        dto.setNextChapterId(next != null ? next.getId() : null);
        return dto;
    }

    @Override
    public List<Category> getAllCategories() {
        return categoryMapper.selectList(
                new LambdaQueryWrapper<Category>().orderByAsc(Category::getSort));
    }

    @Override
    public List<NovelDTO> listByAuthor(Long authorId) {
        List<Novel> novels = this.list(new LambdaQueryWrapper<Novel>()
                .eq(Novel::getAuthorId, authorId)
                .orderByDesc(Novel::getUpdateTime));
        return novels.stream().map(n -> {
            NovelDTO dto = convertToDTO(n);
            long count = chapterMapper.selectCount(
                    new LambdaQueryWrapper<Chapter>().eq(Chapter::getNovelId, n.getId()));
            dto.setChapterCount((int) count);
            return dto;
        }).collect(Collectors.toList());
    }


    public Novel createNovel(Novel novel, Long authorId) {
        novel.setAuthorId(authorId);
        novel.setWordCount(0);
        novel.setRating(new java.math.BigDecimal("0"));
        novel.setRatingCount(0);
        novel.setClickCount(0);
        novel.setCollectCount(0);
        this.save(novel);
        return novel;
    }

    @Override
    public Chapter addChapter(Chapter chapter) {
        Novel novel = this.getById(chapter.getNovelId());
        if (novel == null) {
            throw new BizException(404, "小说不存在");
        }
        Integer maxNo = chapterMapper.selectList(
                new LambdaQueryWrapper<Chapter>()
                        .eq(Chapter::getNovelId, chapter.getNovelId())
                        .orderByDesc(Chapter::getChapterNo)
                        .last("LIMIT 1"))
                .stream().map(Chapter::getChapterNo).findFirst().orElse(0);
        chapter.setChapterNo(maxNo + 1);
        chapter.setWordCount(chapter.getContent() != null ? chapter.getContent().length() : 0);
        chapterMapper.insert(chapter);
        novel.setWordCount(novel.getWordCount() + chapter.getWordCount());
        this.updateById(novel);
        return chapter;
    }

    @Override
    public void updateChapter(Long id, Chapter chapter) {
        Chapter exist = chapterMapper.selectById(id);
        if (exist == null) {
            throw new BizException(404, "章节不存在");
        }
        int oldLen = exist.getContent() != null ? exist.getContent().length() : 0;
        int newLen = chapter.getContent() != null ? chapter.getContent().length() : 0;
        chapter.setId(id);
        chapter.setNovelId(exist.getNovelId());
        chapter.setChapterNo(exist.getChapterNo());
        chapter.setWordCount(newLen);
        chapterMapper.updateById(chapter);
        Novel novel = this.getById(exist.getNovelId());
        novel.setWordCount(novel.getWordCount() - oldLen + newLen);
        this.updateById(novel);
    }

    @Override
    public void deleteChapter(Long id) {
        Chapter chapter = chapterMapper.selectById(id);
        if (chapter == null) {
            throw new BizException(404, "章节不存在");
        }
        chapterMapper.deleteById(id);
        Novel novel = this.getById(chapter.getNovelId());
        if (novel != null) {
            int wordCount = chapter.getWordCount() != null ? chapter.getWordCount() : 0;
            novel.setWordCount(Math.max(0, novel.getWordCount() - wordCount));
            this.updateById(novel);
        }
    }

    @Override
    public List<NovelDTO> search(String keyword, int page, int size) {
        Page<Novel> novelPage = new Page<>(page, size);
        LambdaQueryWrapper<Novel> wrapper = new LambdaQueryWrapper<Novel>()
                .like(Novel::getTitle, keyword)
                .orderByDesc(Novel::getUpdateTime);
        this.page(novelPage, wrapper);
        return novelPage.getRecords().stream().map(this::convertToDTO).collect(Collectors.toList());
    }

    @Override
    public void incrementClick(Long novelId) {
        Novel novel = this.getById(novelId);
        if (novel != null) {
            novel.setClickCount(novel.getClickCount() + 1);
            this.updateById(novel);
        }
    }

    @Override
    public ChapterDTO getChapterContent(Long novelId, Long chapterId, Long userId) {
        Chapter chapter = chapterMapper.selectById(chapterId);
        if (chapter == null || !chapter.getNovelId().equals(novelId)) {
            throw new BizException(404, "章节不存在");
        }
        int price = chapter.getPrice() != null ? chapter.getPrice() : 0;
        ChapterDTO dto = new ChapterDTO();
        dto.setId(chapter.getId());
        dto.setNovelId(chapter.getNovelId());
        dto.setTitle(chapter.getTitle());
        dto.setChapterNo(chapter.getChapterNo());
        dto.setWordCount(chapter.getWordCount());
        dto.setPrice(price);
        dto.setCreateTime(chapter.getCreateTime());

        // Check purchase status
        boolean purchased = price == 0;
        if (!purchased && userId != null) {
            Long count = purchaseMapper.selectCount(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<Purchase>()
                    .eq(Purchase::getUserId, userId)
                    .eq(Purchase::getChapterId, chapterId));
            purchased = count > 0;
        }
        dto.setPurchased(purchased);

        // For paid but unpurchased chapters, don't return content
        if (!purchased) {
            dto.setContent(null);
        } else {
            dto.setContent(chapter.getContent());
        }

        Chapter prev = chapterMapper.selectOne(
                new LambdaQueryWrapper<Chapter>()
                        .eq(Chapter::getNovelId, novelId)
                        .lt(Chapter::getChapterNo, chapter.getChapterNo())
                        .orderByDesc(Chapter::getChapterNo)
                        .last("LIMIT 1"));
        Chapter next = chapterMapper.selectOne(
                new LambdaQueryWrapper<Chapter>()
                        .eq(Chapter::getNovelId, novelId)
                        .gt(Chapter::getChapterNo, chapter.getChapterNo())
                        .orderByAsc(Chapter::getChapterNo)
                        .last("LIMIT 1"));
        dto.setHasPrev(prev != null);
        dto.setHasNext(next != null);
        dto.setPrevChapterId(prev != null ? prev.getId() : null);
        dto.setNextChapterId(next != null ? next.getId() : null);
        return dto;
    }

    @Override
    public void purchaseChapter(Long userId, Long chapterId) {
        Chapter chapter = chapterMapper.selectById(chapterId);
        if (chapter == null) throw new BizException(404, "章节不存在");
        int price = chapter.getPrice() != null ? chapter.getPrice() : 0;
        if (price == 0) throw new BizException(400, "该章节免费，无需购买");

        // Check already purchased
        Long count = purchaseMapper.selectCount(
            new LambdaQueryWrapper<Purchase>()
                .eq(Purchase::getUserId, userId)
                .eq(Purchase::getChapterId, chapterId));
        if (count > 0) throw new BizException(400, "已购买过该章节");

        // Get user balance via Feign
        Result<UserVO> ur = userFeignClient.info(userId);
        if (ur == null || ur.getData() == null) throw new BizException(404, "用户不存在");

        // Check balance via user service
        try {
            userFeignClient.deductBalance(userId, price);
        } catch (Exception e) {
            throw new BizException(400, "余额不足或扣费失败");
        }

        // Record purchase
        Purchase purchase = new Purchase();
        purchase.setUserId(userId);
        purchase.setChapterId(chapterId);
        purchase.setPrice(price);
        purchaseMapper.insert(purchase);
    }

    @Override
    public void deleteNovel(Long novelId) {
        Novel novel = this.getById(novelId);
        if (novel == null) {
            throw new BizException(404, "小说不存在");
        }
        // Delete all purchases for chapters of this novel
        List<Chapter> chapters = chapterMapper.selectList(
                new LambdaQueryWrapper<Chapter>().eq(Chapter::getNovelId, novelId));
        for (Chapter chapter : chapters) {
            purchaseMapper.delete(new LambdaQueryWrapper<Purchase>()
                    .eq(Purchase::getChapterId, chapter.getId()));
        }
        // Delete all chapters of this novel
        chapterMapper.delete(new LambdaQueryWrapper<Chapter>()
                .eq(Chapter::getNovelId, novelId));
        // Delete the novel
        this.removeById(novelId);
    }

    @Override
    public PageResult<NovelDTO> listAllNovels(int page, int size) {
        Page<Novel> novelPage = new Page<>(page, size);
        LambdaQueryWrapper<Novel> wrapper = new LambdaQueryWrapper<Novel>()
                .orderByDesc(Novel::getCreateTime);
        this.page(novelPage, wrapper);
        return buildNovelPageResult(novelPage);
    }

    private NovelDTO convertToDTO(Novel novel) {
        NovelDTO dto = new NovelDTO();
        dto.setId(novel.getId());
        dto.setTitle(novel.getTitle());
        dto.setAuthorId(novel.getAuthorId());
        dto.setCategoryId(novel.getCategoryId());
        dto.setCover(novel.getCover());
        dto.setDescription(novel.getDescription());
        dto.setStatus(novel.getStatus());
        dto.setWordCount(novel.getWordCount());
        dto.setRating(novel.getRating());
        dto.setRatingCount(novel.getRatingCount());
        dto.setClickCount(novel.getClickCount());
        dto.setCollectCount(novel.getCollectCount());
        dto.setIsVip(novel.getIsVip());
        dto.setUpdateTime(novel.getUpdateTime());
        dto.setCreateTime(novel.getCreateTime());
        return dto;
    }

    private PageResult<NovelDTO> buildNovelPageResult(Page<Novel> novelPage) {
        List<NovelDTO> dtos = novelPage.getRecords().stream()
                .map(this::convertToDTO).collect(Collectors.toList());
        for (NovelDTO dto : dtos) {
            try {
                Category cat = categoryMapper.selectById(dto.getCategoryId());
                if (cat != null) dto.setCategoryName(cat.getName());
            } catch (Exception ignored) {}
            try {
                Result<UserVO> ur = userFeignClient.info(dto.getAuthorId());
                if (ur != null && ur.getData() != null) dto.setAuthorName(ur.getData().getNickname());
            } catch (Exception ignored) {
                dto.setAuthorName("佚名");
            }
        }
        return PageResult.of(novelPage.getTotal(), novelPage.getCurrent(),
                novelPage.getSize(), dtos);
    }
}

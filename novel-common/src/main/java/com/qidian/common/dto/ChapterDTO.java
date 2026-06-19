package com.qidian.common.dto;

import java.time.LocalDateTime;

public class ChapterDTO {
    private Long id;
    private Long novelId;
    private String title;
    private String content;
    private Integer chapterNo;
    private Integer wordCount;
    private Integer price;
    private Boolean purchased;
    private Boolean hasPrev;
    private Boolean hasNext;
    private Long prevChapterId;
    private Long nextChapterId;
    private LocalDateTime createTime;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getNovelId() { return novelId; }
    public void setNovelId(Long novelId) { this.novelId = novelId; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    public Integer getChapterNo() { return chapterNo; }
    public void setChapterNo(Integer chapterNo) { this.chapterNo = chapterNo; }
    public Integer getWordCount() { return wordCount; }
    public void setWordCount(Integer wordCount) { this.wordCount = wordCount; }
    public Integer getPrice() { return price; }
    public void setPrice(Integer price) { this.price = price; }
    public Boolean getPurchased() { return purchased; }
    public void setPurchased(Boolean purchased) { this.purchased = purchased; }
    public Boolean getHasPrev() { return hasPrev; }
    public void setHasPrev(Boolean hasPrev) { this.hasPrev = hasPrev; }
    public Boolean getHasNext() { return hasNext; }
    public void setHasNext(Boolean hasNext) { this.hasNext = hasNext; }
    public Long getPrevChapterId() { return prevChapterId; }
    public void setPrevChapterId(Long prevChapterId) { this.prevChapterId = prevChapterId; }
    public Long getNextChapterId() { return nextChapterId; }
    public void setNextChapterId(Long nextChapterId) { this.nextChapterId = nextChapterId; }
    public LocalDateTime getCreateTime() { return createTime; }
    public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }
}

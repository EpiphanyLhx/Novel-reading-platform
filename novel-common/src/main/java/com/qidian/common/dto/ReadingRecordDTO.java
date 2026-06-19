package com.qidian.common.dto;

import java.time.LocalDateTime;

public class ReadingRecordDTO {
    private Long id;
    private Long novelId;
    private String novelTitle;
    private String novelCover;
    private Long chapterId;
    private String chapterTitle;
    private Integer chapterNo;
    private Integer position;
    private LocalDateTime readTime;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getNovelId() { return novelId; }
    public void setNovelId(Long novelId) { this.novelId = novelId; }
    public String getNovelTitle() { return novelTitle; }
    public void setNovelTitle(String novelTitle) { this.novelTitle = novelTitle; }
    public String getNovelCover() { return novelCover; }
    public void setNovelCover(String novelCover) { this.novelCover = novelCover; }
    public Long getChapterId() { return chapterId; }
    public void setChapterId(Long chapterId) { this.chapterId = chapterId; }
    public String getChapterTitle() { return chapterTitle; }
    public void setChapterTitle(String chapterTitle) { this.chapterTitle = chapterTitle; }
    public Integer getChapterNo() { return chapterNo; }
    public void setChapterNo(Integer chapterNo) { this.chapterNo = chapterNo; }
    public Integer getPosition() { return position; }
    public void setPosition(Integer position) { this.position = position; }
    public LocalDateTime getReadTime() { return readTime; }
    public void setReadTime(LocalDateTime readTime) { this.readTime = readTime; }
}

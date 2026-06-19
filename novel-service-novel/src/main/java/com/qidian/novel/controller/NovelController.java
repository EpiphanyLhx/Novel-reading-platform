package com.qidian.novel.controller;

import com.qidian.common.constant.AuthConstant;
import com.qidian.common.dto.*;
import com.qidian.common.entity.Category;
import com.qidian.common.entity.Chapter;
import com.qidian.common.entity.Novel;
import com.qidian.common.utils.JwtUtils;
import com.qidian.novel.mapper.ChapterMapper;
import com.qidian.novel.service.NovelService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.zip.ZipInputStream;
import javax.xml.parsers.DocumentBuilderFactory;
import org.w3c.dom.*;

@RestController
@RequestMapping("/api/novel")
public class NovelController {
    @Autowired
    private NovelService novelService;
    @Autowired
    private ChapterMapper chapterMapper;

    @GetMapping("/home")
    public Result<PageResult<NovelDTO>> home(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size) {
        return Result.ok(novelService.homePage(page, size));
    }

    @GetMapping("/categories")
    public Result<List<Category>> categories() {
        return Result.ok(novelService.getAllCategories());
    }

    @GetMapping("/category/{categoryId}")
    public Result<PageResult<NovelDTO>> listByCategory(
            @PathVariable Long categoryId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size) {
        return Result.ok(novelService.listByCategory(categoryId, page, size));
    }

    @GetMapping("/detail/{id}")
    public Result<NovelDTO> detail(@PathVariable Long id) {
        novelService.incrementClick(id);
        return Result.ok(novelService.getNovelDetail(id));
    }

    @GetMapping("/chapters/{novelId}")
    public Result<List<Chapter>> chapters(@PathVariable Long novelId) {
        return Result.ok(novelService.getChapterList(novelId));
    }

    @GetMapping("/chapter/{novelId}/{chapterId}")
    public Result<ChapterDTO> chapter(@PathVariable Long novelId,
                                       @PathVariable Long chapterId,
                                       @RequestHeader(value = AuthConstant.TOKEN_HEADER, required = false) String token) {
        Long userId = null;
        if (token != null && token.startsWith(AuthConstant.TOKEN_PREFIX)) {
            userId = JwtUtils.getUserId(token.replace(AuthConstant.TOKEN_PREFIX, ""));
        }
        return Result.ok(novelService.getChapterContent(novelId, chapterId, userId));
    }

    @GetMapping("/search")
    public Result<List<NovelDTO>> search(@RequestParam String keyword,
                                          @RequestParam(defaultValue = "1") int page,
                                          @RequestParam(defaultValue = "20") int size) {
        return Result.ok(novelService.search(keyword, page, size));
    }

    @GetMapping("/my")
    public Result<List<NovelDTO>> myNovels(@RequestHeader(AuthConstant.TOKEN_HEADER) String token) {
        Long userId = JwtUtils.getUserId(token.replace(AuthConstant.TOKEN_PREFIX, ""));
        return Result.ok(novelService.listByAuthor(userId));
    }

    @PostMapping("/create")
    public Result<Novel> create(@RequestHeader(AuthConstant.TOKEN_HEADER) String token,
                                 @RequestBody Novel novel) {
        Long userId = JwtUtils.getUserId(token.replace(AuthConstant.TOKEN_PREFIX, ""));
        return Result.ok(novelService.createNovel(novel, userId));
    }

    @PostMapping("/chapter/add")
    public Result<Chapter> addChapter(@RequestHeader(AuthConstant.TOKEN_HEADER) String token,
                                       @RequestBody Chapter chapter) {
        return Result.ok(novelService.addChapter(chapter));
    }

    @PutMapping("/chapter/{id}")
    public Result<?> updateChapter(@PathVariable Long id, @RequestBody Chapter chapter) {
        novelService.updateChapter(id, chapter);
        return Result.ok();
    }

    @DeleteMapping("/chapter/{id}")
    public Result<?> deleteChapter(@PathVariable Long id) {
        novelService.deleteChapter(id);
        return Result.ok();
    }

    @DeleteMapping("/{id}")
    public Result<?> deleteNovel(@RequestHeader(AuthConstant.TOKEN_HEADER) String token,
                                  @PathVariable Long id) {
        Long userId = JwtUtils.getUserId(token.replace(AuthConstant.TOKEN_PREFIX, ""));
        novelService.deleteNovel(id);
        return Result.ok();
    }

    @GetMapping("/admin/list")
    public Result<PageResult<NovelDTO>> adminList(
            @RequestHeader(AuthConstant.TOKEN_HEADER) String token,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size) {
        return Result.ok(novelService.listAllNovels(page, size));
    }

    @GetMapping("/admin/stats")
    public Result<java.util.Map<String, Object>> adminStats(
            @RequestHeader(AuthConstant.TOKEN_HEADER) String token) {
        long novelCount = novelService.count();
        long chapterCount = chapterMapper.selectCount(null);
        java.util.Map<String, Object> stats = new java.util.HashMap<>();
        stats.put("novelCount", novelCount);
        stats.put("chapterCount", chapterCount);
        return Result.ok(stats);
    }

    @PostMapping("/chapter/purchase")
    public Result<?> purchase(@RequestHeader(AuthConstant.TOKEN_HEADER) String token,
                               @RequestParam Long chapterId) {
        Long userId = JwtUtils.getUserId(token.replace(AuthConstant.TOKEN_PREFIX, ""));
        novelService.purchaseChapter(userId, chapterId);
        return Result.ok();
    }

    @PostMapping("/upload-chapter-file")
    public Result<String> uploadChapterFile(@RequestParam("file") MultipartFile file) {
        try {
            String filename = file.getOriginalFilename();
            if (filename == null) return Result.fail("文件名为空");
            String lower = filename.toLowerCase();
            if (lower.endsWith(".txt")) {
                return Result.ok(new String(file.getBytes(), StandardCharsets.UTF_8));
            }
            if (lower.endsWith(".docx")) {
                return Result.ok(extractDocx(file.getInputStream()));
            }
            return Result.fail("仅支持 .txt 和 .docx 文件");
        } catch (Exception e) {
            return Result.fail("文件解析失败: " + e.getMessage());
        }
    }

    private String extractDocx(InputStream in) throws Exception {
        StringBuilder sb = new StringBuilder();
        ZipInputStream zis = new ZipInputStream(new BufferedInputStream(in));
        java.util.zip.ZipEntry entry;
        while ((entry = zis.getNextEntry()) != null) {
            if ("word/document.xml".equals(entry.getName())) {
                ByteArrayOutputStream bos = new ByteArrayOutputStream();
                byte[] buf = new byte[4096];
                int len;
                while ((len = zis.read(buf)) != -1) bos.write(buf, 0, len);
                Document doc = DocumentBuilderFactory.newInstance()
                    .newDocumentBuilder().parse(new ByteArrayInputStream(bos.toByteArray()));
                NodeList pNodes = doc.getElementsByTagName("w:p");
                for (int i = 0; i < pNodes.getLength(); i++) {
                    Node pNode = pNodes.item(i);
                    NodeList children = pNode.getChildNodes();
                    boolean hasText = false;
                    for (int j = 0; j < children.getLength(); j++) {
                        Node child = children.item(j);
                        String t = extractText(child);
                        if (!t.isEmpty()) { sb.append(t); hasText = true; }
                    }
                    if (hasText && i < pNodes.getLength() - 1) sb.append("\n");
                }
                break;
            }
            zis.closeEntry();
        }
        zis.close();
        return sb.toString().replaceAll("\\n{3,}", "\n\n").trim();
    }

    private String extractText(Node node) {
        if (node.getNodeType() == Node.ELEMENT_NODE) {
            String name = node.getLocalName() != null ? node.getLocalName() : node.getNodeName();
            if ("t".equals(name) || "w:t".equals(name)) {
                String text = node.getTextContent();
                return text != null ? text : "";
            }
        }
        StringBuilder sb = new StringBuilder();
        NodeList children = node.getChildNodes();
        for (int i = 0; i < children.getLength(); i++) {
            sb.append(extractText(children.item(i)));
        }
        return sb.toString();
    }
}

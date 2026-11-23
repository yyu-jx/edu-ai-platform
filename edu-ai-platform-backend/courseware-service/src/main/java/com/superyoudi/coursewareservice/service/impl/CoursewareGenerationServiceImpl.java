package com.superyoudi.coursewareservice.service.impl;

import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.Page;
import com.superyoudi.common.constants.UserFileConstants;
import com.superyoudi.common.utils.SimpleCache;
import com.superyoudi.coursewareservice.component.FileZipper;
import com.superyoudi.coursewareservice.component.PlaywrightManager;
import com.superyoudi.coursewareservice.model.common.TableData;
import com.superyoudi.coursewareservice.model.ppt.PresentationData;
import com.superyoudi.coursewareservice.model.ppt.SlideData;
import com.superyoudi.coursewareservice.model.ppt.SlideElement;
import com.superyoudi.coursewareservice.model.word.WordData;
import com.superyoudi.coursewareservice.model.word.WordElement;
import com.superyoudi.coursewareservice.model.word.WordImage;
import com.superyoudi.coursewareservice.model.word.WordParagraph;
import com.superyoudi.coursewareservice.pojo.dto.CoursewareGenData;
import com.superyoudi.coursewareservice.pojo.dto.GenerationStatus;
import com.superyoudi.coursewareservice.pojo.entity.CoursewareRecord;
import com.superyoudi.coursewareservice.service.CoursewareFileRefService;
import com.superyoudi.coursewareservice.service.CoursewareGenerationService;
import com.superyoudi.coursewareservice.service.CoursewareRecordService;
import com.superyoudi.coursewareservice.utils.HtmlDomUtils;
import com.superyoudi.coursewareservice.utils.word.WordTableUtils;
import com.superyoudi.coursewareservice.websocket.CoursewareGenerationEndpoint;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.util.Units;
import org.apache.poi.xslf.usermodel.XMLSlideShow;
import org.apache.poi.xslf.usermodel.XSLFPictureData;
import org.apache.poi.xslf.usermodel.XSLFPictureShape;
import org.apache.poi.xslf.usermodel.XSLFSlide;
import org.apache.poi.xslf.usermodel.XSLFSlideMaster;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFNumbering;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;
import org.apache.poi.xwpf.usermodel.XWPFRun;
import org.springframework.ai.document.Document;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static com.superyoudi.coursewareservice.utils.ppt.PptMediaUtils.addImageElement;
import static com.superyoudi.coursewareservice.utils.ppt.PptMediaUtils.addVideoElement;
import static com.superyoudi.coursewareservice.utils.ppt.PptTableUtils.addTableElement;
import static com.superyoudi.coursewareservice.utils.ppt.PptTextUtils.addTextParagraph;
import static com.superyoudi.coursewareservice.utils.ppt.PptTextUtils.setSlideNote;
import static com.superyoudi.coursewareservice.utils.word.WordImageUtils.addWordImage;
import static com.superyoudi.coursewareservice.utils.word.WordParagraphUtils.createWordParagraph;

/**
 * @author Sijayyx
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CoursewareGenerationServiceImpl implements CoursewareGenerationService {

    private final SimpleCache<Long, Page> pptSlidePageCache = new SimpleCache<>();
    private final SimpleCache<Long, Page> documentPageCache = new SimpleCache<>();

    private final PlaywrightManager playwrightManager;
    private final CoursewareRecordService coursewareRecordService;
    private final CoursewareFileRefService coursewareFileRefService;

    @Value("${app.storage.exports}")
    private String exportFilePath;

    @Override
    public CoursewareRecord recoverCoursewareRecord(Long id) {

        // 查表
        // 如果不存在，则创建，并返回携带新ID的表
        CoursewareRecord cr = coursewareRecordService.getById(id);
        if (cr == null) {
            CoursewareRecord newCr = new CoursewareRecord();
            Long newId = coursewareRecordService.insert(newCr);

            newCr.setId(newId);
            cr = newCr;
            return cr;
        }

        // 恢复缓存
        // 如果任一html文本为空，就不构建对应的缓存
        if (cr.getPptHtml() != null) {
            Page pptSlidePage = pptSlidePageCache.getOrCreate(id, playwrightManager::createPage);
            HtmlDomUtils.setPageHtml(pptSlidePage, cr.getPptHtml());
        }

        if (cr.getWordHtml() != null) {
            Page documentPage = documentPageCache.getOrCreate(id, playwrightManager::createPage);
            HtmlDomUtils.setPageHtml(documentPage, cr.getWordHtml());
        }

        return cr;
    }


    /**
     * 导出课件（直接返回 .pptx）
     * <p>
     * 数据来源：根据 {@code coursewareRecordId} 从数据库读取生成的 ppt_html，
     * 用 Playwright 将每页渲染成图片，构建图片式 .pptx（所见即所得，不可编辑文字）。
     *
     * @return .pptx 文件资源
     */
    @Override
    public Resource exportCourseware(CoursewareGenData coursewareGenData) throws IOException {
        CoursewareRecord record = resolveRecord(coursewareGenData);
        String pptHtml = record.getPptHtml();
        if (pptHtml == null || pptHtml.isBlank()) {
            throw new IllegalArgumentException("课件内容为空，无法导出（请先生成课件）");
        }

        byte[] pptxBytes = buildPptx(renderSlidesToPng(splitSlides(pptHtml)));
        String fileName = "courseware_" + System.currentTimeMillis() + ".pptx";
        Path path = saveToDisk(pptxBytes, fileName);
        saveExportedFileBestEffort(coursewareGenData.getUserId(), fileName, UserFileConstants.TYPE_PPTX);
        return new FileSystemResource(path.toFile());
    }

    /**
     * 导出教案（直接返回 .docx）
     * <p>
     * 数据来源：根据 {@code coursewareRecordId} 从数据库读取生成的 word_html，
     * 整篇渲染后按 A4 高度切片，构建图片式 .docx。
     *
     * @return .docx 文件资源
     */
    @Override
    public Resource exportWord(CoursewareGenData coursewareGenData) throws IOException {
        CoursewareRecord record = resolveRecord(coursewareGenData);
        String wordHtml = record.getWordHtml();
        if (wordHtml == null || wordHtml.isBlank()) {
            throw new IllegalArgumentException("教案内容为空，无法导出（请先生成教案）");
        }

        byte[] docxBytes = buildDocx(renderWordToPageImages(wordHtml));
        String fileName = "plan_" + System.currentTimeMillis() + ".docx";
        Path path = saveToDisk(docxBytes, fileName);
        saveExportedFileBestEffort(coursewareGenData.getUserId(), fileName, UserFileConstants.TYPE_DOCX);
        return new FileSystemResource(path.toFile());
    }

    /**
     * 按 coursewareRecordId 解析课件记录
     */
    private CoursewareRecord resolveRecord(CoursewareGenData coursewareGenData) {
        Long recordId = coursewareGenData.getCoursewareRecordId();
        if (recordId == null) {
            throw new IllegalArgumentException("coursewareRecordId 不能为空");
        }
        CoursewareRecord record = coursewareRecordService.getById(recordId);
        if (record == null) {
            throw new IllegalArgumentException("课件记录不存在: " + recordId);
        }
        return record;
    }

    /**
     * 将字节写入导出目录并返回路径
     */
    private Path saveToDisk(byte[] bytes, String fileName) throws IOException {
        Path path = Paths.get(exportFilePath).resolve(fileName).normalize();
        Files.write(path, bytes);
        return path;
    }

    /**
     * 保存导出文件引用到用户文件列表；失败不影响下载
     */
    private void saveExportedFileBestEffort(Long userId, String fileName, String type) {
        try {
            coursewareFileRefService.saveExportedFile(userId, fileName, type);
        } catch (Exception e) {
            log.warn("保存导出文件引用失败（不影响下载）: {}", e.getMessage());
        }
    }

    /**
     * 按顶层 {@code slide-container} 拆分幻灯片 HTML
     */
    private List<String> splitSlides(String html) {
        List<String> slides = new ArrayList<>();
        if (html == null || html.isBlank()) {
            return slides;
        }
        int idx = 0;
        while (true) {
            int start = html.indexOf("<div class=\"slide-container\"", idx);
            if (start == -1) {
                break;
            }
            int next = html.indexOf("<div class=\"slide-container\"", start + 1);
            int end = next == -1 ? html.length() : next;
            slides.add(html.substring(start, end));
            if (next == -1) {
                break;
            }
            idx = next;
        }
        // 兜底：没有匹配到 slide-container 时，整段当作一页
        if (slides.isEmpty()) {
            slides.add(html);
        }
        return slides;
    }

    /**
     * 将每页幻灯片 HTML 渲染为 PNG 图片（1280x720）
     */
    private List<byte[]> renderSlidesToPng(List<String> slideHtmlList) throws IOException {
        List<byte[]> images = new ArrayList<>();
        try (BrowserContext context = playwrightManager.createContext()) {
            for (String slideHtml : slideHtmlList) {
                Page page = context.newPage();
                try {
                    HtmlDomUtils.setPageHtml(page, slideHtml);
                    page.evaluate("document.body.style.margin='0';document.body.style.padding='0'");
                    page.waitForTimeout(250);
                    images.add(page.locator(".slide-container").screenshot());
                } finally {
                    page.close();
                }
            }
        }
        return images;
    }

    /**
     * 将教案 HTML 整篇渲染为长图，再按 A4 高度切片为多张分页图片
     */
    private List<byte[]> renderWordToPageImages(String wordHtml) throws IOException {
        List<byte[]> pages = new ArrayList<>();
        int pageWidth = 794;  // A4 宽度 @96dpi (210mm)
        int pageHeight = 1123; // A4 高度 @96dpi (297mm)
        try (BrowserContext context = playwrightManager.createContext()) {
            Page page = context.newPage();
            try {
                page.setViewportSize(pageWidth, pageHeight);
                HtmlDomUtils.setPageHtml(page, wordHtml);
                page.evaluate("document.body.style.margin='0';document.body.style.padding='0'");
                page.waitForTimeout(250);
                byte[] fullPng = page.locator("body").screenshot();

                BufferedImage full = ImageIO.read(new ByteArrayInputStream(fullPng));
                if (full == null) {
                    return pages;
                }
                for (int y = 0; y < full.getHeight(); y += pageHeight) {
                    int h = Math.min(pageHeight, full.getHeight() - y);
                    BufferedImage chunk = full.getSubimage(0, y, full.getWidth(), h);
                    ByteArrayOutputStream baos = new ByteArrayOutputStream();
                    ImageIO.write(chunk, "png", baos);
                    pages.add(baos.toByteArray());
                }
            } finally {
                page.close();
            }
        }
        return pages;
    }

    /**
     * 用 Apache POI 构建图片式 PPTX：每张图占一页（16:9）
     */
    private byte[] buildPptx(List<byte[]> slideImages) throws IOException {
        try {
            XMLSlideShow ppt = new XMLSlideShow();
            ppt.setPageSize(new Dimension(960, 540)); // 16:9
            for (byte[] img : slideImages) {
                XSLFSlide slide = ppt.createSlide();
                XSLFPictureData picData = ppt.addPicture(img, XSLFPictureData.PictureType.PNG);
                XSLFPictureShape pic = slide.createPicture(picData);
                pic.setAnchor(new Rectangle(0, 0, 960, 540));
            }
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            ppt.write(baos);
            ppt.close();
            return baos.toByteArray();
        } catch (Exception e) {
            throw new IOException("生成PPT文件失败", e);
        }
    }

    /**
     * 用 Apache POI 构建图片式 DOCX：每张图占一页
     */
    private byte[] buildDocx(List<byte[]> pageImages) throws IOException {
        try {
            XWPFDocument doc = new XWPFDocument();
            for (byte[] img : pageImages) {
                XWPFParagraph paragraph = doc.createParagraph();
                XWPFRun run = paragraph.createRun();
                try (InputStream is = new ByteArrayInputStream(img)) {
                    run.addPicture(is, XWPFDocument.PICTURE_TYPE_PNG, "page.png",
                            Units.toEMU(794), Units.toEMU(1123));
                }
                if (pageImages.indexOf(img) < pageImages.size() - 1) {
                    paragraph.setPageBreak(true);
                }
            }
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            doc.write(baos);
            doc.close();
            return baos.toByteArray();
        } catch (Exception e) {
            throw new IOException("生成教案文件失败", e);
        }
    }

    /**
     * 向前端 websocket 接口发送课件生成状态
     */
    @Override
    public void notifyCoursewareGeneratingStatus(GenerationStatus message) {
        CoursewareGenerationEndpoint.notifyGeneratingStatus(message);
    }

    @Override
    public String getPptHtml(Long coursewareId) {
        String html = getPptSlidePage(coursewareId).innerHTML("body");
        if (html == null || html.isBlank())
            return null;

        return html;
    }

    @Override
    public String getWordHtml(Long coursewareId) {
        String html = getDocumentPage(coursewareId).innerHTML("body");
        if (html == null || html.isBlank())
            return null;

        return html;
    }

    @Override
    public Page getPptSlidePage(Long coursewareId) {
        return pptSlidePageCache.getOrCreate(coursewareId, playwrightManager::createPage);
    }

    @Override
    public Page getDocumentPage(Long coursewareId) {
        return documentPageCache.getOrCreate(coursewareId, playwrightManager::createPage);
    }

    /**
     * 生成 PPT
     *
     * @return PPTX 输入流
     */
    private InputStream createPpt(PresentationData presentationData) {
        if (presentationData == null) {
            log.error("生成PPT失败，presentationData为空");
            return null;
        }

        try {
            // 加载 PPT 初始文件 courseware-service/src/main/resources/office-files/ppt.pptx
            ClassPathResource resource = new ClassPathResource("office-files/ppt.pptx");
            InputStream pptInputStream = resource.getInputStream();

            XMLSlideShow ppt = new XMLSlideShow(pptInputStream);
            List<XSLFSlideMaster> slideMasters = ppt.getSlideMasters();
            Dimension pageSize = ppt.getPageSize();

            for (SlideData slideData : presentationData.getSlides()) {

                XSLFSlide slide = ppt.createSlide(slideMasters.get(0).getSlideLayouts()[0]);

                // 设置幻灯片备注
                setSlideNote(ppt, slide, slideData.getSlideNote());

                // 解析元素
                for (SlideElement slideElement : slideData.getSlideElements()) {
                    switch (slideElement.getElemType()) {
                        case TEXT ->
                                addTextParagraph(slideElement.getRect(), slideElement.asTextParagraph(), slide, pageSize);
                        case IMAGE ->
                                addImageElement(slideElement.getRect(), slideElement.asImageUrl(), ppt, slide, pageSize);
                        case TABLE ->
                                addTableElement(slideElement.getRect(), slideElement.asTableData(), slide, pageSize);
                        case VIDEO ->
                                addVideoElement(slideElement.getRect(), slideElement.asVideoData(), ppt, slide, pageSize);
                    }
                }

            }

            try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
                ppt.write(baos);
                ppt.close();
                pptInputStream.close();

                return new ByteArrayInputStream(baos.toByteArray());
            }
        } catch (Exception e) {
            log.error("保存PPT文件失败", e);
            return null;
        }
    }


    /**
     * 生成Word
     *
     * @return Word 输入流
     */
    public InputStream createWord(WordData wordData) {

        if (wordData == null) {
            log.error("生成Word失败，wordData为空");
            return null;
        }

        XWPFDocument document = new XWPFDocument();

        XWPFNumbering docNumbering = document.createNumbering();

        List<WordElement> wordElements = wordData.getWordElements();

        for (WordElement wordElement : wordElements) {
            // 创建段落
            switch (wordElement.getType()) {
                case TEXT -> {
                    WordParagraph wordParagraph = wordElement.asWordParagraph();
                    createWordParagraph(wordParagraph, document, docNumbering);
                }
                // 创建图片
                case IMAGE -> {
                    WordImage wordImage = wordElement.asWordImage();
                    addWordImage(document, wordImage);
                }
                // 创建表格
                case TABLE -> {
                    TableData tableData = wordElement.asTableData();
                    WordTableUtils.createTableElement(tableData, document);
                }
            }
        }

        try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            document.write(baos);
            document.close();

            return new ByteArrayInputStream(baos.toByteArray());
        } catch (Exception e) {
            log.error("生成Word文件失败", e);
            return null;
        }

    }

    @Override
    public List<Document> searchUserDocuments(Integer userId, String query) {
        return List.of();
    }

    @Override
    public List<Document> searchGlobalDocuments(String query) {
        return List.of();
    }

    @Override
    public String generateImageUrl(String prompt, int width, int height) {
        return "";
    }

}

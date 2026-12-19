package com.sliit.feedback.web;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.sliit.feedback.domain.session.FeedbackSession;
import com.sliit.feedback.exception.SessionClosedException;
import com.sliit.feedback.exception.ValidationException;
import com.sliit.feedback.service.AccessCodeService;
import com.sliit.feedback.service.QrCodeGenerator;
import com.sliit.feedback.service.SessionService;

/** Lets an administrator generate a one-time ZIP containing codes and matching QR images. */
@Controller
@RequestMapping("/admin/sessions/{sessionId}/codes")
public class AdminAccessCodeController {
    private static final int MAX_PREVIEW_BATCH_SIZE = 60;
    private static final String PENDING_ARCHIVE_PREFIX = "pendingAccessCodeArchive.";
    private final AccessCodeService accessCodes;
    private final SessionService sessions;
    private final QrCodeGenerator qrCodeGenerator;
    private final String baseUrl;
    private final int maxBatchSize;
    private final int defaultBatchSize;

    /**
     * Creates the controller with code services and the configured public application URL.
     * @param accessCodes one-use code service
     * @param sessions session lookup service
     * @param qrCodeGenerator QR image generator
     * @param baseUrl public application base URL placed into links
     * @param maxBatchSize maximum permitted batch size
     * @param defaultBatchSize initial form value
     */
    public AdminAccessCodeController(AccessCodeService accessCodes, SessionService sessions,
                                     QrCodeGenerator qrCodeGenerator,
                                     @Value("${feedback.base-url:http://localhost:8081}") String baseUrl,
                                     @Value("${feedback.access-codes.max-batch:1000}") int maxBatchSize,
                                     @Value("${feedback.access-codes.default-batch:30}") int defaultBatchSize) {
        this.accessCodes = accessCodes;
        this.sessions = sessions;
        this.qrCodeGenerator = qrCodeGenerator;
        this.baseUrl = baseUrl.replaceAll("/+$", "");
        this.maxBatchSize = maxBatchSize;
        this.defaultBatchSize = defaultBatchSize;
    }

    /**
     * Shows the code count and a form for generating a new batch.
     * @param sessionId session for which codes can be created
     * @param model view data
     * @return template name
     */
    @GetMapping
    public String page(@PathVariable long sessionId, Model model) {
        FeedbackSession session = sessions.getById(sessionId);
        model.addAttribute("feedbackSession", session);
        model.addAttribute("unusedCodeCount", accessCodes.countUnused(sessionId));
        model.addAttribute("maxBatchSize", maxBatchSize);
        model.addAttribute("defaultBatchSize", defaultBatchSize);
        model.addAttribute("previewBatchSize", MAX_PREVIEW_BATCH_SIZE);
        model.addAttribute("feedbackBaseUrl", baseUrl);
        model.addAttribute("feedbackUrlIsLocal", isLocalAddress(baseUrl));
        return "admin/sessions/codes";
    }

    private boolean isLocalAddress(String url) {
        try {
            String host = URI.create(url).getHost();
            return host == null || host.equalsIgnoreCase("localhost")
                    || host.equals("127.0.0.1") || host.equals("0.0.0.0")
                    || host.equals("::1");
        } catch (IllegalArgumentException exception) {
            return true;
        }
    }

    /**
     * Generates a downloadable ZIP with a CSV and QR PNG for each new code.
     * @param sessionId session receiving the codes
     * @param count number of new codes
     * @param redirect redirect attributes used to display validation errors
     * @return ZIP response or redirect after a validation error
     */
    @PostMapping
    public Object download(@PathVariable long sessionId, @RequestParam int count,
                           RedirectAttributes redirect) {
        try {
            List<String> codes = accessCodes.generateBatch(sessionId, count);
            byte[] archive = createArchive(sessionId, codes);
            String fileName = "feedback-codes-session-" + sessionId + ".zip";
            return ResponseEntity.ok()
                    .contentType(MediaType.parseMediaType("application/zip"))
                    .cacheControl(CacheControl.noStore())
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + fileName + "\"")
                    .body(archive);
        } catch (ValidationException | SessionClosedException exception) {
            redirect.addFlashAttribute("error", exception.getMessage());
            return "redirect:/admin/sessions/" + sessionId + "/codes";
        }
    }

    /** Generates one-time codes and displays their QR images on the same page.
     * @param sessionId session receiving the codes
     * @param count number of new codes to create
     * @param model view data
     * @param httpSession short-lived storage for the matching ZIP download
     * @param redirect redirect attributes used to display validation errors
     * @return QR preview page or redirect after a validation error
     */
    @PostMapping("/preview")
    public Object preview(@PathVariable long sessionId, @RequestParam int count, Model model,
                          HttpSession httpSession, RedirectAttributes redirect) {
        if (count < 1 || count > MAX_PREVIEW_BATCH_SIZE) {
            redirect.addFlashAttribute("error", "Choose between 1 and "
                    + MAX_PREVIEW_BATCH_SIZE + " QR codes for an on-page preview.");
            return "redirect:/admin/sessions/" + sessionId + "/codes";
        }
        try {
            FeedbackSession feedbackSession = sessions.getById(sessionId);
            List<String> codes = accessCodes.generateBatch(sessionId, count);
            List<QrPreview> previews = codes.stream().map(code -> {
                String link = feedbackLink(sessionId, code);
                String image = Base64.getEncoder().encodeToString(qrCodeGenerator.toPng(link, 320, 320));
                return new QrPreview(image);
            }).toList();

            httpSession.setAttribute(PENDING_ARCHIVE_PREFIX + sessionId, createArchive(sessionId, codes));
            model.addAttribute("feedbackSession", feedbackSession);
            model.addAttribute("unusedCodeCount", accessCodes.countUnused(sessionId));
            model.addAttribute("maxBatchSize", maxBatchSize);
            model.addAttribute("defaultBatchSize", defaultBatchSize);
            model.addAttribute("previewBatchSize", MAX_PREVIEW_BATCH_SIZE);
            model.addAttribute("feedbackBaseUrl", baseUrl);
            model.addAttribute("feedbackUrlIsLocal", isLocalAddress(baseUrl));
            model.addAttribute("generatedQrs", previews);
            model.addAttribute("generatedQrCount", previews.size());
            return "admin/sessions/codes";
        } catch (ValidationException | SessionClosedException exception) {
            redirect.addFlashAttribute("error", exception.getMessage());
            return "redirect:/admin/sessions/" + sessionId + "/codes";
        }
    }

    /** Downloads the matching ZIP once, after its generated codes were previewed.
     * @param sessionId session that owns the batch
     * @param httpSession short-lived batch storage
     * @param redirect redirect attributes used when there is no pending batch
     * @return ZIP response or redirect back to the code page
     */
    @GetMapping("/download")
    public Object downloadPreviewedBatch(@PathVariable long sessionId, HttpSession httpSession,
                                         RedirectAttributes redirect) {
        Object pending = httpSession.getAttribute(PENDING_ARCHIVE_PREFIX + sessionId);
        if (!(pending instanceof byte[] archive)) {
            redirect.addFlashAttribute("error", "Generate a QR batch before downloading it.");
            return "redirect:/admin/sessions/" + sessionId + "/codes";
        }
        httpSession.removeAttribute(PENDING_ARCHIVE_PREFIX + sessionId);
        String fileName = "feedback-codes-session-" + sessionId + ".zip";
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType("application/zip"))
                .cacheControl(CacheControl.noStore())
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + fileName + "\"")
                .body(archive);
    }

    private String feedbackLink(long sessionId, String code) {
        return baseUrl + "/feedback/" + sessionId + "?code="
                + URLEncoder.encode(code, StandardCharsets.UTF_8);
    }

    private record QrPreview(String imageBase64) { }

    private byte[] createArchive(long sessionId, List<String> codes) {
        try (ByteArrayOutputStream bytes = new ByteArrayOutputStream();
             ZipOutputStream zip = new ZipOutputStream(bytes, StandardCharsets.UTF_8)) {
            StringBuilder csv = new StringBuilder("number,access_code,feedback_link\r\n");
            for (int index = 0; index < codes.size(); index++) {
                String code = codes.get(index);
                String link = feedbackLink(sessionId, code);
                csv.append(index + 1).append(',').append(code).append(',').append(link).append("\r\n");
                zip.putNextEntry(new ZipEntry(String.format("qr/code-%03d.png", index + 1)));
                zip.write(qrCodeGenerator.toPng(link, 320, 320));
                zip.closeEntry();
            }
            zip.putNextEntry(new ZipEntry("codes.csv"));
            zip.write(csv.toString().getBytes(StandardCharsets.UTF_8));
            zip.closeEntry();
            zip.finish();
            return bytes.toByteArray();
        } catch (IOException exception) {
            throw new IllegalStateException("Could not create the code download", exception);
        }
    }
}

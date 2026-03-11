package ehacks._6.server.controller;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Base64;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Random;
import java.util.Set;
import java.util.stream.Collectors;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import javax.imageio.ImageIO;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCrypt;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import ehacks._6.server.dto.Admin.AdminCreateRequest;
import ehacks._6.server.dto.Admin.AdminDeleteRequest;
import ehacks._6.server.dto.Admin.AdminUpdateRequest;
import ehacks._6.server.dto.Admin.Role.AdminRoleCreateRequest;
import ehacks._6.server.dto.Admin.Role.AdminRoleDeleteRequest;
import ehacks._6.server.dto.Admin.Role.AdminRoleUpdateRequest;
import ehacks._6.server.dto.BaseResponse;
import ehacks._6.server.dto.Challenge.ChallengeCompletionResponse;
import ehacks._6.server.dto.Email.AdminAnnouncementRequest;
import ehacks._6.server.dto.Email.EmailRequest;
import ehacks._6.server.dto.Faq.FaqQuestionCreateRequest;
import ehacks._6.server.dto.Faq.FaqQuestionDeleteRequest;
import ehacks._6.server.dto.Faq.FaqQuestionUpdateRequest;
import ehacks._6.server.dto.Judge.JudgeCreateRequest;
import ehacks._6.server.dto.Judge.JudgeLoginRequest;
import ehacks._6.server.dto.Judge.JudgeSubmissionUpsertRequest;
import ehacks._6.server.dto.Judge.TeamCategoryUpdateRequest;
import ehacks._6.server.dto.Login.ForgotPasswordRequest;
import ehacks._6.server.dto.Login.LoginRequest;
import ehacks._6.server.dto.Login.PasswordResetRequest;
import ehacks._6.server.dto.Notification.SiteNotificationResponse;
import ehacks._6.server.dto.Register.RegisterGetResponse;
import ehacks._6.server.dto.Register.RegisterRequest;
import ehacks._6.server.dto.Register.RegisterUpdateRequest;
import ehacks._6.server.dto.Schedule.ScheduleCreateRequest;
import ehacks._6.server.dto.Schedule.ScheduleUpdateRequest;
import ehacks._6.server.dto.Sponsor.SponsorCreateRequest;
import ehacks._6.server.dto.Sponsor.SponsorDeleteRequest;
import ehacks._6.server.dto.Sponsor.SponsorUpdateRequest;
import ehacks._6.server.dto.Team.TeamCreateRequest;
import ehacks._6.server.dto.Team.TeamGetAllResponse;
import ehacks._6.server.dto.Team.TeamJoinRequestsResponse;
import ehacks._6.server.dto.Team.TeamMemberResponse;
import ehacks._6.server.dto.Team.TeamUpdateRequest;
import ehacks._6.server.dto.Test.TestRequest;
import ehacks._6.server.entity.Admin;
import ehacks._6.server.entity.AdminRole;
import ehacks._6.server.entity.Challenge;
import ehacks._6.server.entity.EventDetails;
import ehacks._6.server.entity.FaqQuestion;
import ehacks._6.server.entity.Judge;
import ehacks._6.server.entity.JudgeQuestion;
import ehacks._6.server.entity.JudgeSubmission;
import ehacks._6.server.entity.Registration;
import ehacks._6.server.entity.ScheduleEvent;
import ehacks._6.server.entity.ShirtSize;
import ehacks._6.server.entity.SiteNotification;
import ehacks._6.server.entity.Sponsor;
import ehacks._6.server.entity.Team;
import ehacks._6.server.entity.TeamMember;
import ehacks._6.server.entity.TeamRequest;
import ehacks._6.server.lib.AdminPermissions;
import ehacks._6.server.lib.AdminPermissionsTypes;
import ehacks._6.server.lib.AdminVerify;
import ehacks._6.server.lib.EmailService;
import ehacks._6.server.lib.TeamRequestStatus;
import ehacks._6.server.lib.UserAltName;
import ehacks._6.server.repository.AdminRepository;
import ehacks._6.server.repository.AdminRoleRepository;
import ehacks._6.server.repository.ChallengeCompletionRepository;
import ehacks._6.server.repository.ChallengeRepository;
import ehacks._6.server.repository.EventDetailsRepository;
import ehacks._6.server.repository.FaqQuestionRepository;
import ehacks._6.server.repository.JudgeQuestionRepository;
import ehacks._6.server.repository.JudgeRepository;
import ehacks._6.server.repository.JudgeSubmissionRepository;
import ehacks._6.server.repository.RegistrationRepository;
import ehacks._6.server.repository.ScheduleRepository;
import ehacks._6.server.repository.ShirtSizeRepository;
import ehacks._6.server.repository.SiteNotificationRepository;
import ehacks._6.server.repository.SponsorRepository;
import ehacks._6.server.repository.TeamRequestRepository;
import ehacks._6.server.repository.teamMemberRepository;
import ehacks._6.server.repository.teamRepository;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import tools.jackson.databind.ObjectMapper;

@RestController
@RequestMapping("/api")
public class ApiController {

    private static final Logger logger = LoggerFactory.getLogger(ApiController.class);

    private static final String UPLOAD_DIR = "/app/uploads/";
    private static final List<String> allowedExtensions = List.of(".pdf", ".doc", ".docx");
    private final Random random = new Random();
    private final SecureRandom secureRandom = new SecureRandom();
    private final ObjectMapper objectMapper = new ObjectMapper();
    private static final String JUDGE_SESSION_KEY = "judgeId";
    private static final String JUDGE_AUTH_HEADER = "X-Judge-Auth";
    private static final String JUDGE_AUTH_VERSION = "v1";
    private static final long JUDGE_AUTH_TTL_MS = 12L * 60L * 60L * 1000L;
    private static final String JUDGE_AUTH_ALGORITHM = "HmacSHA256";
    private static final int JUDGE_SCORE_MULTIPLIER = 200;
    private static final List<String> PROJECT_CATEGORIES = List.of("mobile-apps", "games", "websites",
            "web-extensions");
    private static final String JUDGE_CODE_ALPHABET = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
    private final String judgeAuthSecret = System.getenv().getOrDefault("JUDGE_AUTH_SECRET",
            "ehacks-judge-auth-dev-fallback-change-me");

    @Autowired
    private RegistrationRepository registrationRepository;

    @Autowired
    private ShirtSizeRepository shirtSizeRepository;

    @Autowired
    private ScheduleRepository scheduleRepository;

    @Autowired
    private SponsorRepository sponsorRepository;

    @Autowired
    private FaqQuestionRepository faqQuestionRepository;

    @Autowired
    private AdminRepository adminRepository;

    @Autowired
    private AdminRoleRepository adminRoleRepository;

    private AdminVerify adminVerify;

    @Autowired
    private EventDetailsRepository eventDetailsRepository;

    @Autowired
    private EmailService emailService;

    @Autowired
    private teamMemberRepository teamMemberRepository;

    @Autowired
    private teamRepository teamRepository;
    @Autowired
    private ChallengeRepository challengeRepository;
    @Autowired
    private ChallengeCompletionRepository challengeCompletionRepository;
    @Autowired
    private TeamRequestRepository teamRequestRepository;

    @Autowired
    private SiteNotificationRepository siteNotificationRepository;

    @Autowired
    private JudgeRepository judgeRepository;

    @Autowired
    private JudgeQuestionRepository judgeQuestionRepository;

    @Autowired
    private JudgeSubmissionRepository judgeSubmissionRepository;

    /**
     * Sanitizes a filename by removing/replacing invalid characters.
     * Converts email-based filenames to safe format.
     */
    private String sanitizeFilename(String email, String extension) {
        // Remove invalid filename characters and use hash of email for uniqueness
        String sanitized = email.replaceAll("[^a-zA-Z0-9._-]", "_");
        // Limit length to prevent filesystem issues
        if (sanitized.length() > 50) {
            sanitized = sanitized.substring(0, 50);
        }
        return sanitized + extension;
    }

    private boolean isLikelyImageBytes(byte[] bytes) {
        if (bytes == null || bytes.length == 0) {
            return false;
        }
        try {
            return ImageIO.read(new ByteArrayInputStream(bytes)) != null;
        } catch (IOException e) {
            logger.warn("Failed to validate uploaded image bytes: {}", e.getMessage());
            return false;
        }
    }

    /**
     * Extracts file extension from base64 data URI.
     * Returns appropriate extension for resume files (.pdf, .doc, .docx)
     */
    private String getFileExtensionFromDataUri(String base64Data) {
        if (base64Data == null || base64Data.isEmpty()) {
            return ".pdf"; // default
        }
        String lower = base64Data.toLowerCase();
        if (lower.startsWith("data:")) {
            // Extract MIME type from data URI
            if (lower.contains("application/pdf")) {
                return ".pdf";
            } else if (lower.contains("application/msword")) {
                return ".doc";
            } else if (lower.contains("application/vnd.openxmlformats-officedocument.wordprocessingml.document")) {
                return ".docx";
            }
        }
        // Default to .pdf if unable to detect
        return ".pdf";
    }

    private Admin getCurrentAdminFromSession(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("userId") == null) {
            return null;
        }
        return adminRepository.findByAdminId((Long) session.getAttribute("userId"));
    }

    private Judge getCurrentJudge(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute(JUDGE_SESSION_KEY) == null) {
            return getJudgeFromAuthHeader(request);
        }
        Long judgeId = (Long) session.getAttribute(JUDGE_SESSION_KEY);
        Judge judge = judgeRepository.findById(judgeId).orElse(null);
        if (judge == null || !Boolean.TRUE.equals(judge.getIsActive())) {
            return getJudgeFromAuthHeader(request);
        }
        return judge;
    }

    private String createJudgeAuthToken(Judge judge) {
        long expiresAt = System.currentTimeMillis() + JUDGE_AUTH_TTL_MS;
        String payload = JUDGE_AUTH_VERSION + ":" + judge.getId() + ":" + expiresAt;
        String encodedPayload = Base64.getUrlEncoder().withoutPadding()
                .encodeToString(payload.getBytes(StandardCharsets.UTF_8));
        String signature = signJudgeTokenPayload(payload);
        return encodedPayload + "." + signature;
    }

    private String signJudgeTokenPayload(String payload) {
        try {
            Mac mac = Mac.getInstance(JUDGE_AUTH_ALGORITHM);
            mac.init(new SecretKeySpec(judgeAuthSecret.getBytes(StandardCharsets.UTF_8), JUDGE_AUTH_ALGORITHM));
            byte[] signatureBytes = mac.doFinal(payload.getBytes(StandardCharsets.UTF_8));
            return Base64.getUrlEncoder().withoutPadding().encodeToString(signatureBytes);
        } catch (Exception e) {
            throw new RuntimeException("Unable to sign judge auth payload", e);
        }
    }

    private Judge getJudgeFromAuthHeader(HttpServletRequest request) {
        String token = request.getHeader(JUDGE_AUTH_HEADER);
        if (token == null || token.trim().isEmpty()) {
            return null;
        }

        try {
            String[] tokenParts = token.trim().split("\\.");
            if (tokenParts.length != 2) {
                return null;
            }

            byte[] payloadBytes = Base64.getUrlDecoder().decode(tokenParts[0]);
            String payload = new String(payloadBytes, StandardCharsets.UTF_8);

            String expectedSignature = signJudgeTokenPayload(payload);
            if (!MessageDigest.isEqual(expectedSignature.getBytes(StandardCharsets.UTF_8),
                    tokenParts[1].getBytes(StandardCharsets.UTF_8))) {
                return null;
            }

            String[] payloadParts = payload.split(":");
            if (payloadParts.length != 3 || !JUDGE_AUTH_VERSION.equals(payloadParts[0])) {
                return null;
            }

            Long judgeId = Long.valueOf(payloadParts[1]);
            long expiresAt = Long.parseLong(payloadParts[2]);
            if (expiresAt < System.currentTimeMillis()) {
                return null;
            }

            Judge judge = judgeRepository.findById(judgeId).orElse(null);
            if (judge == null || !Boolean.TRUE.equals(judge.getIsActive())) {
                return null;
            }

            return judge;
        } catch (Exception e) {
            return null;
        }
    }

    private boolean canViewJudges(Admin admin) {
        return admin != null
                && admin.getPermissionSummary() != null
                && admin.getPermissionSummary().manageJudges != null
                && Boolean.TRUE.equals(admin.getPermissionSummary().manageJudges.viewJudges);
    }

    private boolean canCreateJudges(Admin admin) {
        return admin != null
                && admin.getPermissionSummary() != null
                && admin.getPermissionSummary().manageJudges != null
                && Boolean.TRUE.equals(admin.getPermissionSummary().manageJudges.createJudges);
    }

    private boolean canEditJudges(Admin admin) {
        return admin != null
                && admin.getPermissionSummary() != null
                && admin.getPermissionSummary().manageJudges != null
                && Boolean.TRUE.equals(admin.getPermissionSummary().manageJudges.editJudges);
    }

    private boolean canAssignJudges(Admin admin) {
        return admin != null
                && admin.getPermissionSummary() != null
                && admin.getPermissionSummary().manageJudges != null
                && Boolean.TRUE.equals(admin.getPermissionSummary().manageJudges.assignJudges);
    }

    private boolean canEditRegistrations(Admin admin) {
        return admin != null
                && admin.getPermissionSummary() != null
                && admin.getPermissionSummary().manageRegistrations != null
                && Boolean.TRUE.equals(admin.getPermissionSummary().manageRegistrations.editRegistrations);
    }

    private String normalizeProjectCategory(String category) {
        if (category == null) {
            return null;
        }
        String normalized = category.trim().toLowerCase();
        if (normalized.isEmpty()) {
            return null;
        }
        if (Arrays.asList("mobile", "mobile-app", "mobile-apps", "mobile_apps", "mobile app", "mobile apps")
                .contains(normalized)) {
            return "mobile-apps";
        }
        if (Arrays.asList("game", "games").contains(normalized)) {
            return "games";
        }
        if (Arrays.asList("website", "websites", "web", "site").contains(normalized)) {
            return "websites";
        }
        if (Arrays.asList("web-extension", "web-extensions", "extension", "extensions", "web extension",
                "web extensions").contains(normalized)) {
            return "web-extensions";
        }
        return PROJECT_CATEGORIES.contains(normalized) ? normalized : null;
    }

    private String toDisplayCategory(String normalizedCategory) {
        if ("mobile-apps".equals(normalizedCategory)) {
            return "Mobile Apps";
        }
        if ("games".equals(normalizedCategory)) {
            return "Games";
        }
        if ("websites".equals(normalizedCategory)) {
            return "Websites";
        }
        if ("web-extensions".equals(normalizedCategory)) {
            return "Web Extensions";
        }
        return normalizedCategory;
    }

    private List<Map<String, String>> defaultQuestionSetForCategory(String category) {
        List<Map<String, String>> questions = new ArrayList<>();
        if ("mobile-apps".equals(category)) {
            questions.add(Map.of("id", "innovation", "label", "Innovation and originality", "description",
                    "How novel and creative the core idea is compared with existing mobile solutions."));
            questions.add(Map.of("id", "ux", "label", "Mobile UX and accessibility", "description",
                    "How intuitive, accessible, and easy the app is to use on mobile devices."));
            questions.add(Map.of("id", "performance", "label", "Performance and responsiveness", "description",
                    "How quickly screens and actions respond under normal user interactions."));
            questions.add(Map.of("id", "stability", "label", "Stability and reliability", "description",
                    "How consistently the app behaves without crashes, freezes, or major errors."));
            questions.add(Map.of("id", "impact", "label", "Real-world impact", "description",
                    "How strongly the project addresses a meaningful user or business problem."));
            return questions;
        }
        if ("games".equals(category)) {
            questions.add(Map.of("id", "innovation", "label", "Innovation and originality", "description",
                    "How fresh and creative the game concept is versus common game patterns."));
            questions.add(Map.of("id", "gameplay", "label", "Gameplay quality and engagement", "description",
                    "How enjoyable, clear, and engaging the core gameplay loop is."));
            questions.add(Map.of("id", "design", "label", "Game design and balance", "description",
                    "How well mechanics, pacing, and challenge are balanced for players."));
            questions.add(Map.of("id", "technical", "label", "Technical implementation", "description",
                    "How solidly core systems are built and integrated from a technical perspective."));
            questions.add(Map.of("id", "polish", "label", "Visual/audio polish", "description",
                    "How complete and cohesive presentation feels, including visuals, sound, and feedback."));
            return questions;
        }
        if ("websites".equals(category)) {
            questions.add(Map.of("id", "innovation", "label", "Innovation and originality", "description",
                    "How novel and creative the website concept is compared with existing web solutions."));
            questions.add(Map.of("id", "ux", "label", "User experience and accessibility", "description",
                    "How intuitive, inclusive, and easy navigation is for different users."));
            questions.add(Map.of("id", "technical", "label", "Technical implementation", "description",
                    "How well the site architecture, frontend logic, and integrations are implemented."));
            questions.add(Map.of("id", "performance", "label", "Performance and responsiveness", "description",
                    "How fast pages load and react across common browsing scenarios."));
            questions.add(Map.of("id", "impact", "label", "Real-world impact", "description",
                    "How effectively the website solves a real user or organizational need."));
            return questions;
        }
        if ("web-extensions".equals(category)) {
            questions.add(Map.of("id", "innovation", "label", "Innovation and originality", "description",
                    "How original and creative the extension idea is for browser-based workflows."));
            questions.add(Map.of("id", "utility", "label", "Usefulness and user value", "description",
                    "How much practical value the extension provides in everyday use."));
            questions.add(Map.of("id", "integration", "label", "Browser/platform integration", "description",
                    "How naturally the extension fits browser behavior and user flow."));
            questions.add(Map.of("id", "technical", "label", "Technical implementation", "description",
                    "How robustly extension logic, APIs, and architecture are implemented."));
            questions.add(Map.of("id", "security", "label", "Security and privacy considerations", "description",
                    "How safely permissions, data handling, and user privacy are managed."));
            return questions;
        }
        return questions;
    }

    private String fallbackQuestionDescription(String category, String questionKey, String label) {
        List<Map<String, String>> defaults = defaultQuestionSetForCategory(category);
        for (Map<String, String> entry : defaults) {
            if (questionKey != null && questionKey.equals(entry.get("id"))) {
                return entry.get("description");
            }
        }

        if ("mobile-apps".equals(category)) {
            if ("problem_definition".equals(questionKey)) {
                return "How clearly the team defines the user problem and demonstrates a strong fit for the target audience.";
            }
            if ("technical_depth".equals(questionKey)) {
                return "How well the solution architecture is designed and whether implementation choices show technical maturity.";
            }
            if ("usability_quality".equals(questionKey)) {
                return "How intuitive onboarding is and how effectively accessibility and usability are addressed.";
            }
            if ("execution_completeness".equals(questionKey)) {
                return "How complete core features are and whether the app works reliably in standard usage scenarios.";
            }
            if ("future_potential".equals(questionKey)) {
                return "How well the project can scale and evolve after the hackathon into a more mature product.";
            }
        }

        if ("games".equals(category)) {
            if ("problem_definition".equals(questionKey)) {
                return "How clearly the core game concept is communicated and how well it matches the intended player base.";
            }
            if ("technical_depth".equals(questionKey)) {
                return "How strong and maintainable the game systems are from both design and technical standpoints.";
            }
            if ("usability_quality".equals(questionKey)) {
                return "How easy the controls are to learn, how smooth onboarding is, and whether accessibility is considered.";
            }
            if ("execution_completeness".equals(questionKey)) {
                return "How complete the playable experience is and how reliably gameplay works without major issues.";
            }
            if ("future_potential".equals(questionKey)) {
                return "How likely players are to return and how well the concept can grow after the hackathon.";
            }
        }

        if ("websites".equals(category)) {
            if ("problem_definition".equals(questionKey)) {
                return "How clearly the website addresses a user problem and serves the intended audience.";
            }
            if ("technical_depth".equals(questionKey)) {
                return "How sound the technical structure is, including frontend logic, integration, and maintainability.";
            }
            if ("usability_quality".equals(questionKey)) {
                return "How intuitive navigation is and how well usability and accessibility best practices are applied.";
            }
            if ("execution_completeness".equals(questionKey)) {
                return "How complete the key flows are and whether the site behaves reliably for typical users.";
            }
            if ("future_potential".equals(questionKey)) {
                return "How feasible it is to scale features and evolve the project after the event.";
            }
        }

        if ("web-extensions".equals(category)) {
            if ("problem_definition".equals(questionKey)) {
                return "How clearly the extension targets a workflow pain point and fits user browsing habits.";
            }
            if ("technical_depth".equals(questionKey)) {
                return "How effectively browser APIs are used and how robust the extension architecture is.";
            }
            if ("usability_quality".equals(questionKey)) {
                return "How clearly permissions are explained and how easy the extension is to adopt and use.";
            }
            if ("execution_completeness".equals(questionKey)) {
                return "How complete key functionality is and how reliably the extension works in common scenarios.";
            }
            if ("future_potential".equals(questionKey)) {
                return "How well the extension can be expanded with new capabilities after the hackathon.";
            }
        }

        return label == null ? "" : "Explanation for: " + label;
    }

    private String normalizeQuestionKey(String questionKey) {
        if (questionKey == null) {
            return null;
        }
        String normalized = questionKey.trim().toLowerCase().replaceAll("[^a-z0-9_-]", "-").replaceAll("-+", "-");
        if (normalized.startsWith("-")) {
            normalized = normalized.substring(1);
        }
        if (normalized.endsWith("-")) {
            normalized = normalized.substring(0, normalized.length() - 1);
        }
        return normalized.isEmpty() ? null : normalized;
    }

    @Transactional
    private void ensureJudgeQuestionsSeeded() {
        if (judgeQuestionRepository.count() > 0) {
            return;
        }

        Timestamp now = new Timestamp(System.currentTimeMillis());
        List<JudgeQuestion> seedRows = new ArrayList<>();

        for (String category : PROJECT_CATEGORIES) {
            List<Map<String, String>> defaults = defaultQuestionSetForCategory(category);
            for (int i = 0; i < defaults.size(); i++) {
                Map<String, String> question = defaults.get(i);
                JudgeQuestion row = new JudgeQuestion();
                row.setProjectCategory(category);
                row.setQuestionKey(question.get("id"));
                row.setLabel(question.get("label"));
                row.setDescription(question.get("description"));
                row.setDisplayOrder(i + 1);
                row.setIsActive(true);
                row.setCreatedAt(now);
                row.setUpdatedAt(now);
                seedRows.add(row);
            }
        }

        if (!seedRows.isEmpty()) {
            judgeQuestionRepository.saveAll(seedRows);
        }
    }

    private List<Map<String, String>> questionSetForCategory(String category) {
        ensureJudgeQuestionsSeeded();
        List<JudgeQuestion> rows = judgeQuestionRepository
                .findByProjectCategoryAndIsActiveTrueOrderByDisplayOrderAscIdAsc(category);

        List<Map<String, String>> questions = rows.stream().map(question -> {
            Map<String, String> row = new HashMap<>();
            row.put("id", question.getQuestionKey());
            row.put("label", question.getLabel());
            row.put("description", question.getDescription() == null
                    ? fallbackQuestionDescription(category, question.getQuestionKey(), question.getLabel())
                    : question.getDescription());
            return row;
        }).collect(Collectors.toList());

        if (!questions.isEmpty()) {
            return questions;
        }
        return defaultQuestionSetForCategory(category);
    }

    private String generateJudgeCode() {
        while (true) {
            StringBuilder code = new StringBuilder(18);
            for (int i = 0; i < 18; i++) {
                int idx = secureRandom.nextInt(JUDGE_CODE_ALPHABET.length());
                code.append(JUDGE_CODE_ALPHABET.charAt(idx));
            }
            String candidate = code.toString();
            if (!judgeRepository.existsByLoginCode(candidate)) {
                return candidate;
            }
        }
    }

    private int computeTotalPoints(Map<String, Integer> answers) {
        int total = 0;
        if (answers == null) {
            return total;
        }
        for (Integer score : answers.values()) {
            if (score != null) {
                total += score * JUDGE_SCORE_MULTIPLIER;
            }
        }
        return total;
    }

    private int safePoints(Integer points) {
        return points == null ? 0 : points;
    }

    private List<ChallengeCompletionResponse> sortedChallengeCompletionsForUser(Long userId) {
        List<ChallengeCompletionResponse> completions = challengeCompletionRepository.findAllByUser_Id(userId);
        completions.sort((left, right) -> {
            Timestamp leftTime = left == null ? null : left.getCompletionTime();
            Timestamp rightTime = right == null ? null : right.getCompletionTime();
            if (leftTime == null && rightTime == null) {
                return 0;
            }
            if (leftTime == null) {
                return 1;
            }
            if (rightTime == null) {
                return -1;
            }
            return rightTime.compareTo(leftTime);
        });
        return completions;
    }

    private Map<Long, Integer> buildFinalJudgePointsByTeamId() {
        Map<Long, Integer> judgePointsByTeamId = new HashMap<>();
        Map<Long, Integer> scoreSumByTeamId = new HashMap<>();
        Map<Long, Integer> scoreCountByTeamId = new HashMap<>();

        for (JudgeSubmission submission : judgeSubmissionRepository.findByIsDraftFalse()) {
            Long teamId = submission.getTeamId();
            if (teamId == null) {
                continue;
            }

            int submissionPoints = safePoints(submission.getTotalPoints());
            scoreSumByTeamId.merge(teamId, submissionPoints,
                    (left, right) -> safePoints(left) + safePoints(right));
            scoreCountByTeamId.merge(teamId, 1,
                    (left, right) -> safePoints(left) + safePoints(right));
        }

        for (Map.Entry<Long, Integer> entry : scoreSumByTeamId.entrySet()) {
            Long teamId = entry.getKey();
            int sum = safePoints(entry.getValue());
            int count = safePoints(scoreCountByTeamId.get(teamId));
            if (count <= 0) {
                continue;
            }

            // Average judge contribution so teams are not advantaged by higher judge
            // volume.
            judgePointsByTeamId.put(teamId, Math.round((float) sum / (float) count));
        }

        return judgePointsByTeamId;
    }

    private int displayedTeamPoints(Team team, Map<Long, Integer> judgePointsByTeamId) {
        if (team == null || team.getId() == null) {
            return 0;
        }
        return safePoints(team.getTotalPoints()) + judgePointsByTeamId.getOrDefault(team.getId(), 0);
    }

    private Team copyTeamForDisplay(Team source, Map<Long, Integer> judgePointsByTeamId, Integer rank) {
        Team copy = new Team();
        copy.setId(source.getId());
        copy.setName(source.getName());
        copy.setInviteCode(source.getInviteCode());
        copy.setGithubRepo(source.getGithubRepo());
        copy.setDevpostLink(source.getDevpostLink());
        copy.setLookingFor(source.getLookingFor());
        copy.setRequestStatus(source.getRequestStatus());
        copy.setInstallationId(source.getInstallationId());
        copy.setProjectCategory(source.getProjectCategory());
        copy.setTotalPoints(displayedTeamPoints(source, judgePointsByTeamId));
        copy.setRank(rank);
        return copy;
    }

    private List<Team> sortTeamsByDisplayedPoints(List<Team> teams, Map<Long, Integer> judgePointsByTeamId) {
        List<Team> sorted = new ArrayList<>(teams);
        sorted.sort((a, b) -> {
            int pointsCompare = Integer.compare(displayedTeamPoints(b, judgePointsByTeamId),
                    displayedTeamPoints(a, judgePointsByTeamId));
            if (pointsCompare != 0) {
                return pointsCompare;
            }
            return String.valueOf(a.getName()).compareToIgnoreCase(String.valueOf(b.getName()));
        });
        return sorted;
    }

    private int rankForTeamId(Long teamId, List<Team> sortedTeams) {
        for (int i = 0; i < sortedTeams.size(); i++) {
            if (teamId != null && teamId.equals(sortedTeams.get(i).getId())) {
                return i + 1;
            }
        }
        return 0;
    }

    private int challengePointsForTeam(Team team) {
        return team == null ? 0 : safePoints(team.getTotalPoints());
    }

    private int judgePointsForTeam(Team team, Map<Long, Integer> judgePointsByTeamId) {
        if (team == null || team.getId() == null) {
            return 0;
        }
        return judgePointsByTeamId.getOrDefault(team.getId(), 0);
    }

    private boolean hasSavedPlacementOrder(List<Team> teams) {
        if (teams == null || teams.isEmpty()) {
            return false;
        }

        Set<Integer> ranks = new HashSet<>();
        for (Team team : teams) {
            if (team == null || team.getRank() == null || team.getRank() <= 0) {
                return false;
            }
            ranks.add(team.getRank());
        }

        if (ranks.size() != teams.size()) {
            return false;
        }

        int minRank = Collections.min(ranks);
        int maxRank = Collections.max(ranks);
        return minRank == 1 && maxRank == teams.size();
    }

    private List<Team> orderedTeamsForPlacements(Map<Long, Integer> judgePointsByTeamId) {
        List<Team> teams = teamRepository.findAll();
        if (hasSavedPlacementOrder(teams)) {
            return teamRepository.findAllByOrderByRankAscIdAsc();
        }
        return sortTeamsByDisplayedPoints(teams, judgePointsByTeamId);
    }

    private List<Map<String, Object>> buildPlacementRows(List<Team> orderedTeams,
            Map<Long, Integer> judgePointsByTeamId) {
        List<Map<String, Object>> rows = new ArrayList<>();
        for (int i = 0; i < orderedTeams.size(); i++) {
            Team team = orderedTeams.get(i);
            int challengePoints = challengePointsForTeam(team);
            int judgePoints = judgePointsForTeam(team, judgePointsByTeamId);

            Map<String, Object> row = new HashMap<>();
            row.put("teamId", team.getId());
            row.put("teamName", team.getName());
            row.put("challengePoints", challengePoints);
            row.put("judgePoints", judgePoints);
            row.put("totalPoints", challengePoints + judgePoints);
            row.put("placement", i + 1);
            rows.add(row);
        }
        return rows;
    }

    private Integer parsePlacementInt(Object value) {
        if (value == null) {
            return null;
        }
        if (value instanceof Number) {
            return ((Number) value).intValue();
        }
        try {
            return Integer.valueOf(value.toString());
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    private Long parsePlacementLong(Object value) {
        if (value == null) {
            return null;
        }
        if (value instanceof Number) {
            return ((Number) value).longValue();
        }
        try {
            return Long.valueOf(value.toString());
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    private BaseResponse errorResponse(String message) {
        BaseResponse resp = new BaseResponse();
        resp.setSuccess(false);
        resp.setMessage(message);
        resp.setData(null);
        return resp;
    }

    private BaseResponse okResponse(String message, Object data) {
        BaseResponse resp = new BaseResponse();
        resp.setSuccess(true);
        resp.setMessage(message);
        resp.setData(data);
        return resp;
    }

    // #region Testing
    @PostMapping("/test")
    public ResponseEntity<BaseResponse> test(@RequestBody TestRequest req, HttpServletRequest request) {
        // verify passcode
        String passcode = "30$^FESiRavW@0^6#tsCUj@jzgjLyHu^531z9STfskzMx7Ml6NB@9hyxHWc%wGtK%5@!4OFBMbXPyZ3saoDeNyVIg5KJGa&fzjQRZmXgzdKYo!ZkCQM8E1q%DdNj*r1l";
        if (!passcode.equals(req.getPasscode())) {
            BaseResponse resp = new BaseResponse();
            resp.setSuccess(false);
            resp.setMessage("Invalid passcode");
            resp.setData(null);
            return ResponseEntity.badRequest().body(resp);
        }
        // Set adminId in session
        HttpSession session = request.getSession(true);
        session.setAttribute("userId", 1);
        BaseResponse resp = new BaseResponse();
        resp.setSuccess(true);
        resp.setMessage("Test endpoint reached, userId set in session");
        resp.setData(null);
        return ResponseEntity.ok(resp);
    }

    // #endregion Testing
    // #region Status
    @GetMapping("/status")
    public ResponseEntity<BaseResponse> status() {
        BaseResponse resp = new BaseResponse();
        resp.setSuccess(true);
        resp.setMessage("Status OK");
        resp.setData(null);
        return ResponseEntity.ok(resp);
    }

    @GetMapping("/notifications/active")
    public ResponseEntity<BaseResponse> getActiveNotifications() {
        try {
            List<SiteNotification> notifications = siteNotificationRepository.findActiveNotifications();
            List<SiteNotificationResponse> responseData = notifications.stream()
                    .map(n -> new SiteNotificationResponse(
                            n.getId(),
                            n.getTitle(),
                            n.getMessage(),
                            n.getSeverity(),
                            n.getDisplayOrder()))
                    .collect(Collectors.toList());

            BaseResponse resp = new BaseResponse();
            resp.setSuccess(true);
            resp.setMessage("Active notifications fetched");
            resp.setData(responseData);
            return ResponseEntity.ok(resp);
        } catch (Exception ex) {
            logger.error("Failed to fetch active notifications", ex);
            BaseResponse resp = new BaseResponse();
            resp.setSuccess(false);
            resp.setMessage("Failed to fetch active notifications");
            resp.setData(Collections.emptyList());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(resp);
        }
    }

    // #endregion Status
    // #region Registration
    @PostMapping({ "/registrations" })
    @Transactional
    public ResponseEntity<BaseResponse> register(@RequestBody RegisterRequest req) {
        try {
            // Validate required fields
            if (req.getShirtSize() == null && req.getShirtSizeName() == null) {
                Byte shirtSize = 0; // default to none
                req.setShirtSize(shirtSize);
                req.setShirtSizeName("None");
            }
            if (req.getEmail() == null || req.getFirstName() == null || req.getLastName() == null
                    || req.getPassword() == null || req.getSchool() == null || req.getShirtSize() == null
                    || req.getSchoolYear() == null || req.getMajor() == null || req.getNeedsTransport() == null
                    || req.getAllergies() == null) {
                BaseResponse resp = new BaseResponse();
                resp.setSuccess(false);
                resp.setMessage("Invalid registration data");
                resp.setData(req);
                return ResponseEntity.badRequest().body(resp);
            }
            // Check if email already exists
            if (registrationRepository.existsByEmail(req.getEmail())) {
                logger.warn("Email already registered: {}", req.getEmail());
                BaseResponse resp = new BaseResponse();
                resp.setSuccess(false);
                resp.setMessage("Email already registered");
                resp.setData(null);
                return ResponseEntity.badRequest().body(resp);
            }
            // Validate and check shirt size availability
            Optional<ShirtSize> shirtSizeOpt = Optional.empty();
            Byte shirtSizeRaw = req.getShirtSize();
            if (shirtSizeRaw != null) {
                try {
                    Byte id = shirtSizeRaw;
                    shirtSizeOpt = shirtSizeRepository.findBySizeId(id);
                } catch (NumberFormatException ex) {
                    shirtSizeOpt = shirtSizeRepository.findBySizeId(shirtSizeRaw);
                }
            } else if (req.getShirtSizeName() != null) {
                shirtSizeOpt = shirtSizeRepository.findBySizeNameIgnoreCase(req.getShirtSizeName());
            }
            if (!shirtSizeOpt.isPresent()) {
                logger.warn("Invalid shirt size requested: {} / {}", shirtSizeRaw, req.getShirtSizeName());
                BaseResponse resp = new BaseResponse();
                resp.setSuccess(false);
                resp.setMessage("Invalid shirt size");
                resp.setData(null);
                return ResponseEntity.badRequest().body(resp);
            }
            String resumePath = "";
            Path resumeFilePath = null; // Track the path for error logging
            // Handle resumeBase64 if provided (strip data URI prefix if present)
            if (req.getResumeBase64() != null && !req.getResumeBase64().isEmpty()) {
                try {
                    String b64 = req.getResumeBase64().trim();
                    // Detect file extension before stripping data URI prefix
                    String fileExtension = getFileExtensionFromDataUri(b64);
                    int comma = b64.indexOf(',');
                    if (comma >= 0) {
                        b64 = b64.substring(comma + 1);
                    }
                    b64 = b64.replaceAll("\\s", "");
                    byte[] decoded = java.util.Base64.getDecoder().decode(b64);
                    Path uploadDir = Paths.get(UPLOAD_DIR);
                    if (!Files.exists(uploadDir)) {
                        logger.info("Creating upload directory: {}", uploadDir.toAbsolutePath());
                        Files.createDirectories(uploadDir);
                        // Set directory permissions to 777
                        Files.setPosixFilePermissions(uploadDir,
                                java.util.EnumSet.of(
                                        java.nio.file.attribute.PosixFilePermission.OWNER_READ,
                                        java.nio.file.attribute.PosixFilePermission.OWNER_WRITE,
                                        java.nio.file.attribute.PosixFilePermission.OWNER_EXECUTE,
                                        java.nio.file.attribute.PosixFilePermission.GROUP_READ,
                                        java.nio.file.attribute.PosixFilePermission.GROUP_WRITE,
                                        java.nio.file.attribute.PosixFilePermission.GROUP_EXECUTE,
                                        java.nio.file.attribute.PosixFilePermission.OTHERS_READ,
                                        java.nio.file.attribute.PosixFilePermission.OTHERS_WRITE,
                                        java.nio.file.attribute.PosixFilePermission.OTHERS_EXECUTE));
                    }
                    String fileName = sanitizeFilename(req.getEmail(), "_resume" + fileExtension);
                    resumeFilePath = Paths.get(UPLOAD_DIR, fileName);
                    logger.info("Attempting to save resume file to: {}", resumeFilePath.toAbsolutePath());
                    Files.write(resumeFilePath, decoded);
                    resumePath = resumeFilePath.toString();
                    logger.info("Successfully saved resume file: {}", resumePath);
                } catch (IllegalArgumentException e) {
                    logger.error("Invalid Base64 data for resume upload: {}", e.getMessage());
                    BaseResponse resp = new BaseResponse();
                    resp.setSuccess(false);
                    resp.setMessage("Failed to decode and save resume file: invalid Base64 data");
                    resp.setData(null);
                    return ResponseEntity.badRequest().body(resp);
                } catch (java.nio.file.AccessDeniedException e) {
                    logger.error("Access denied while saving resume file to {}: {}. Check directory permissions.",
                            resumeFilePath != null ? resumeFilePath.toAbsolutePath() : "unknown path",
                            e.getMessage(), e);
                    BaseResponse resp = new BaseResponse();
                    resp.setSuccess(false);
                    resp.setMessage("Server permission error: Unable to save resume file. Please contact support.");
                    resp.setData(null);
                    return ResponseEntity.status(500).body(resp);
                } catch (IOException e) {
                    logger.error("IOException while saving resume file to {}: {}",
                            resumeFilePath != null ? resumeFilePath.toAbsolutePath() : "unknown path",
                            e.getMessage(), e);
                    BaseResponse resp = new BaseResponse();
                    resp.setSuccess(false);
                    resp.setMessage("Failed to decode and save resume file: " + e.getMessage());
                    resp.setData(null);
                    return ResponseEntity.badRequest().body(resp);
                }
            }
            ShirtSize shirtSizeEntity = shirtSizeOpt.get();
            // Encrypt password
            String passwordHash = BCrypt.hashpw(req.getPassword(), BCrypt.gensalt());
            // Create alt name for user (pass repository so generator can check duplicates)
            UserAltName altNameGen = new UserAltName(registrationRepository);
            System.out.println("Generated alt name: " + altNameGen.getAltName());
            // Create and save registration
            Registration registration = new Registration();
            registration.setEmail(req.getEmail());
            registration.setPasswordHash(passwordHash);
            registration.setCheckedIn(false); // Will be set to true after event check-in
            registration.setShirtSize(shirtSizeEntity);
            registration.setFirstName(req.getFirstName());
            registration.setLastName(req.getLastName());
            registration.setResume(resumePath);
            registration.setSchool(req.getSchool());
            registration.setSchoolYear(req.getSchoolYear());
            registration.setMajor(req.getMajor());
            registration.setNeedsTransport(req.getNeedsTransport());
            registration.setAllergies(req.getAllergies());
            registration.setGithubUsername(req.getGithubUsername());
            registration.setProfilePictureUrl("");
            registration.setAltName(altNameGen.getAltName());
            registration.setAltProfilePictureUrl(altNameGen.getImageUrl());
            registration.setAltColorForeground(altNameGen.getColorPair().foregroundHexCode);
            registration.setAltColorBackground(altNameGen.getColorPair().backgroundHexCode);
            registrationRepository.save(registration);

            // Removed because this is for shirt reservation only,
            // but keeping the logic in case we want to decrement later
            // if (shirtSize.getSizeAmount() <= 0) {
            // logger.warn("Shirt size {} is out of stock", req.getShirtSize());
            // BaseResponse resp = new BaseResponse();
            // resp.setSuccess(false);
            // resp.setMessage("Shirt size out of stock");
            // resp.setData(null);
            // return ResponseEntity.badRequest().body(resp);
            // }

            // Increment shirt size inventory
            int updated = shirtSizeRepository.incrementSizeAmount(shirtSizeEntity.getSizeId());
            if (updated == 0) {
                // Race condition - someone else took the last shirt
                logger.warn("Shirt size {} became unavailable during registration", shirtSizeEntity.getSizeName());
                BaseResponse resp = new BaseResponse();
                resp.setSuccess(false);
                resp.setMessage("Shirt size no longer available");
                resp.setData(null);
                return ResponseEntity.badRequest().body(resp);
            }
            // Create team member default
            TeamMember teamMember = new TeamMember();
            teamMember.setIsCaptain(false);
            teamMember.setTeam(null);
            teamMember.setUserId(registration.getId());
            teamMember.setPoints(0);
            // Save team member
            teamMemberRepository.save(teamMember);
            // Send email to new user
            emailService.sendEmail(
                    registration.getEmail(),
                    "siue.ehacks@gmail.com",
                    """
                            Thank you for registering for eHacks. We are excited to have you join us!

                            If you have any questions, feel free to reply to this email or contact us through our website.

                            Also feel free to join our discord: https://discord.gg/xze7wVbYvs
                            """,
                    "eHacks No Reply",
                    "Welcome to eHacks!");
            BaseResponse resp = new BaseResponse();
            resp.setSuccess(true);
            resp.setMessage("Registered successfully");
            resp.setData(null);
            return ResponseEntity.ok(resp);
        } catch (DataAccessException | IllegalArgumentException e) {
            logger.error("Error during registration: {}", e.getMessage());
            BaseResponse resp = new BaseResponse();
            resp.setSuccess(false);
            resp.setMessage("Error during registration: " + e.getMessage());
            resp.setData(null);
            return ResponseEntity.status(500).body(resp);
        }
    }

    @GetMapping("/registrations")
    public ResponseEntity<BaseResponse> listRegistrations() {
        try {
            // Get all registrations
            List<Registration> registrations = registrationRepository.findAll();
            List<RegisterGetResponse> registrationResponses = registrations.stream()
                    .map(RegisterGetResponse::new)
                    .collect(Collectors.toList());
            // Create response
            BaseResponse resp = new BaseResponse();
            resp.setSuccess(true);
            resp.setMessage("Registrations retrieved successfully");
            resp.setData(registrationResponses);
            return ResponseEntity.ok(resp);
        } catch (DataAccessException e) {
            BaseResponse resp = new BaseResponse();
            resp.setSuccess(false);
            resp.setMessage("Error retrieving registrations: " + e.getMessage());
            resp.setData(Collections.emptyList());
            return ResponseEntity.status(500).body(resp);
        }
    }

    @GetMapping("/registrations/transportCount")
    public ResponseEntity<BaseResponse> getTransportationNeedsCount() {
        try {
            long count = registrationRepository.findByNeedsTransportTrue().spliterator().getExactSizeIfKnown();
            BaseResponse resp = new BaseResponse();
            resp.setSuccess(true);
            resp.setMessage("Transportation needs count retrieved successfully");
            resp.setData(count);
            return ResponseEntity.ok(resp);
        } catch (DataAccessException e) {
            BaseResponse resp = new BaseResponse();
            resp.setSuccess(false);
            resp.setMessage("Error retrieving transportation needs count: " + e.getMessage());
            resp.setData(null);
            return ResponseEntity.status(500).body(resp);
        }
    }

    @PutMapping("/admins/registrations/{registrationId}/check-in")
    @Transactional
    public ResponseEntity<BaseResponse> adminCheckInParticipant(@PathVariable("registrationId") Long registrationId,
            HttpServletRequest request) {
        return updateParticipantCheckInStatusByAdmin(registrationId, true, request);
    }

    @PutMapping("/admins/registrations/{registrationId}/check-out")
    @Transactional
    public ResponseEntity<BaseResponse> adminCheckOutParticipant(@PathVariable("registrationId") Long registrationId,
            HttpServletRequest request) {
        return updateParticipantCheckInStatusByAdmin(registrationId, false, request);
    }

    private ResponseEntity<BaseResponse> updateParticipantCheckInStatusByAdmin(Long registrationId, boolean checkedIn,
            HttpServletRequest request) {
        try {
            Admin currentAdmin = getCurrentAdminFromSession(request);
            if (currentAdmin == null) {
                return ResponseEntity.status(401).body(errorResponse("Unauthorized"));
            }
            if (!canEditRegistrations(currentAdmin)) {
                return ResponseEntity.status(403)
                        .body(errorResponse("Insufficient permissions to update participant check-in status"));
            }

            Registration registration = registrationRepository.findById(registrationId).orElse(null);
            if (registration == null) {
                return ResponseEntity.badRequest().body(errorResponse("Participant not found"));
            }

            registration.setCheckedIn(checkedIn);
            registrationRepository.save(registration);

            Map<String, Object> data = new HashMap<>();
            data.put("registrationId", registration.getId());
            data.put("checkedIn", registration.getCheckedIn());
            return ResponseEntity.ok(okResponse(
                    checkedIn ? "Participant checked in successfully" : "Participant checked out successfully", data));
        } catch (Exception e) {
            return ResponseEntity.status(500)
                    .body(errorResponse("Error updating participant check-in status: " + e.getMessage()));
        }
    }

    @PutMapping("/registrations")
    @Transactional
    public ResponseEntity<BaseResponse> updateRegistration(@RequestBody RegisterUpdateRequest req,
            HttpServletRequest request) {
        try {
            // Validate required fields
            if (req.getId() == null) {
                BaseResponse resp = new BaseResponse();
                resp.setSuccess(false);
                resp.setMessage("Invalid registration data");
                resp.setData(null);
                return ResponseEntity.badRequest().body(resp);
            }
            // verify id matches session userId
            HttpSession session = request.getSession(false);
            if (session == null || session.getAttribute("userId") == null
                    || !session.getAttribute("userId").toString().equals(req.getId().toString())) {
                BaseResponse resp = new BaseResponse();
                resp.setSuccess(false);
                resp.setMessage("Unauthorized to update this registration");
                resp.setData(null);
                return ResponseEntity.status(403).body(resp);
            }
            // Find existing registration
            Optional<Registration> regOpt = registrationRepository.findById(req.getId());
            if (!regOpt.isPresent()) {
                BaseResponse resp = new BaseResponse();
                resp.setSuccess(false);
                resp.setMessage("Registration not found");
                resp.setData(null);
                return ResponseEntity.badRequest().body(resp);
            }
            // Update registration fields and save
            Registration registration = regOpt.get();
            if (req.getFirstName() != null) {
                registration.setFirstName(req.getFirstName());
            }
            if (req.getLastName() != null) {
                registration.setLastName(req.getLastName());
            }
            if (req.getEmail() != null) {
                registration.setEmail(req.getEmail());
            }
            if (req.getSchool() != null) {
                registration.setSchool(req.getSchool());
            }
            if (req.getShirtSize() != null) {
                // Validate and check shirt size availability
                Optional<ShirtSize> shirtSizeOpt = Optional.empty();
                String shirtSizeRaw = req.getShirtSize();
                if (shirtSizeRaw != null) {
                    try {
                        Byte id = Byte.valueOf(shirtSizeRaw);
                        shirtSizeOpt = shirtSizeRepository.findBySizeId(id);
                    } catch (NumberFormatException ex) {
                        shirtSizeOpt = shirtSizeRepository.findBySizeNameIgnoreCase(shirtSizeRaw);
                    }
                } else if (req.getShirtSizeName() != null) {
                    shirtSizeOpt = shirtSizeRepository.findBySizeNameIgnoreCase(req.getShirtSizeName());
                }
                if (!shirtSizeOpt.isPresent()) {
                    BaseResponse resp = new BaseResponse();
                    resp.setSuccess(false);
                    resp.setMessage("Invalid shirt size");
                    resp.setData(null);
                    return ResponseEntity.badRequest().body(resp);
                }
                // Decrement old shirt size amount
                ShirtSize oldShirtSize = registration.getShirtSize();
                shirtSizeRepository.decrementSizeAmount(oldShirtSize.getSizeId());
                // Increment new shirt size amount
                ShirtSize shirtSize = shirtSizeOpt.get();
                shirtSizeRepository.incrementSizeAmount(shirtSize.getSizeId());
                registration.setShirtSize(shirtSize);
            }
            if (req.getSchoolYear() != null) {
                registration.setSchoolYear(req.getSchoolYear());
            }
            if (req.getMajor() != null) {
                registration.setMajor(req.getMajor());
            }
            if (req.getNeedsTransport() != null) {
                registration.setNeedsTransport(req.getNeedsTransport());
            }
            if (req.getAllergies() != null) {
                registration.setAllergies(req.getAllergies());
            }
            if (req.getGithubUsername() != null) {
                registration.setGithubUsername(req.getGithubUsername());
            }
            // Handle resumeBase64 if provided (strip data URI prefix if present)
            Path updateResumeFilePath = null; // Track the path for error logging
            if (req.getResumeBase64() != null && !req.getResumeBase64().isEmpty()) {
                try {
                    String b64 = req.getResumeBase64().trim();
                    // Detect file extension before stripping data URI prefix
                    String fileExtension = getFileExtensionFromDataUri(b64);
                    int comma = b64.indexOf(',');
                    if (comma >= 0) {
                        b64 = b64.substring(comma + 1);
                    }
                    b64 = b64.replaceAll("\\s", "");
                    byte[] decoded = java.util.Base64.getDecoder().decode(b64);
                    Path uploadDir = Paths.get(UPLOAD_DIR);
                    if (!Files.exists(uploadDir)) {
                        logger.info("Creating upload directory: {}", uploadDir.toAbsolutePath());
                        Files.createDirectories(uploadDir);
                        // Set directory permissions to 777
                        Files.setPosixFilePermissions(uploadDir,
                                java.util.EnumSet.of(
                                        java.nio.file.attribute.PosixFilePermission.OWNER_READ,
                                        java.nio.file.attribute.PosixFilePermission.OWNER_WRITE,
                                        java.nio.file.attribute.PosixFilePermission.OWNER_EXECUTE,
                                        java.nio.file.attribute.PosixFilePermission.GROUP_READ,
                                        java.nio.file.attribute.PosixFilePermission.GROUP_WRITE,
                                        java.nio.file.attribute.PosixFilePermission.GROUP_EXECUTE,
                                        java.nio.file.attribute.PosixFilePermission.OTHERS_READ,
                                        java.nio.file.attribute.PosixFilePermission.OTHERS_WRITE,
                                        java.nio.file.attribute.PosixFilePermission.OTHERS_EXECUTE));
                    }
                    String fileName = sanitizeFilename(req.getEmail(), "_resume" + fileExtension);
                    updateResumeFilePath = Paths.get(UPLOAD_DIR, fileName);
                    logger.info("Attempting to save resume file to: {}", updateResumeFilePath.toAbsolutePath());
                    Files.write(updateResumeFilePath, decoded);
                    req.setResume(updateResumeFilePath.toString());
                    logger.info("Successfully saved resume file: {}", updateResumeFilePath);
                } catch (IllegalArgumentException e) {
                    logger.error("Invalid Base64 data for resume upload: {}", e.getMessage());
                    BaseResponse resp = new BaseResponse();
                    resp.setSuccess(false);
                    resp.setMessage("Failed to decode and save resume file: invalid Base64 data");
                    resp.setData(null);
                    return ResponseEntity.badRequest().body(resp);
                } catch (java.nio.file.AccessDeniedException e) {
                    logger.error("Access denied while saving resume file to {}: {}. Check directory permissions.",
                            updateResumeFilePath != null ? updateResumeFilePath.toAbsolutePath() : "unknown path",
                            e.getMessage(), e);
                    BaseResponse resp = new BaseResponse();
                    resp.setSuccess(false);
                    resp.setMessage("Server permission error: Unable to save resume file. Please contact support.");
                    resp.setData(null);
                    return ResponseEntity.status(500).body(resp);
                } catch (IOException e) {
                    logger.error("IOException while saving resume file to {}: {}",
                            updateResumeFilePath != null ? updateResumeFilePath.toAbsolutePath() : "unknown path",
                            e.getMessage(), e);
                    BaseResponse resp = new BaseResponse();
                    resp.setSuccess(false);
                    resp.setMessage("Failed to decode and save resume file: " + e.getMessage());
                    resp.setData(null);
                    return ResponseEntity.badRequest().body(resp);
                }
            }
            if (req.getResume() != null) {
                registration.setResume(req.getResume());
            }
            Path updatePfpFilePath = null; // Track the path for error logging
            String rawProfilePicture = req.getProfilePictureUrl();
            String profilePicturePayload = rawProfilePicture == null ? "" : rawProfilePicture.trim();
            boolean hasProfilePictureUpload = !profilePicturePayload.isEmpty()
                    && !"null".equalsIgnoreCase(profilePicturePayload)
                    && !"undefined".equalsIgnoreCase(profilePicturePayload);
            if (hasProfilePictureUpload) {
                try {
                    String b64 = profilePicturePayload;
                    int comma = b64.indexOf(',');
                    if (comma >= 0) {
                        b64 = b64.substring(comma + 1);
                    }
                    b64 = b64.replaceAll("\\s", "");
                    byte[] decoded = java.util.Base64.getDecoder().decode(b64);
                    if (decoded.length == 0 || !isLikelyImageBytes(decoded)) {
                        BaseResponse resp = new BaseResponse();
                        resp.setSuccess(false);
                        resp.setMessage("Failed to decode and save profile picture file: invalid image data");
                        resp.setData(null);
                        return ResponseEntity.badRequest().body(resp);
                    }
                    Path uploadDir = Paths.get(UPLOAD_DIR);
                    if (!Files.exists(uploadDir)) {
                        logger.info("Creating upload directory: {}", uploadDir.toAbsolutePath());
                        Files.createDirectories(uploadDir);
                        // Set directory permissions to 777
                        Files.setPosixFilePermissions(uploadDir,
                                java.util.EnumSet.of(
                                        java.nio.file.attribute.PosixFilePermission.OWNER_READ,
                                        java.nio.file.attribute.PosixFilePermission.OWNER_WRITE,
                                        java.nio.file.attribute.PosixFilePermission.OWNER_EXECUTE,
                                        java.nio.file.attribute.PosixFilePermission.GROUP_READ,
                                        java.nio.file.attribute.PosixFilePermission.GROUP_WRITE,
                                        java.nio.file.attribute.PosixFilePermission.GROUP_EXECUTE,
                                        java.nio.file.attribute.PosixFilePermission.OTHERS_READ,
                                        java.nio.file.attribute.PosixFilePermission.OTHERS_WRITE,
                                        java.nio.file.attribute.PosixFilePermission.OTHERS_EXECUTE));
                    }
                    String fileName = sanitizeFilename(req.getEmail(), "_pfp.png");
                    updatePfpFilePath = Paths.get(UPLOAD_DIR, fileName);
                    logger.info("Attempting to save profile picture to: {}", updatePfpFilePath.toAbsolutePath());
                    Files.write(updatePfpFilePath, decoded);
                    registration.setProfilePictureUrl(updatePfpFilePath.toString());
                    logger.info("Successfully saved profile picture: {}", updatePfpFilePath);
                } catch (IllegalArgumentException e) {
                    logger.error("Invalid Base64 data for profile picture upload: {}", e.getMessage());
                    BaseResponse resp = new BaseResponse();
                    resp.setSuccess(false);
                    resp.setMessage("Failed to decode and save profile picture file: invalid Base64 data");
                    resp.setData(null);
                    return ResponseEntity.badRequest().body(resp);
                } catch (java.nio.file.AccessDeniedException e) {
                    logger.error("Access denied while saving profile picture to {}: {}. Check directory permissions.",
                            updatePfpFilePath != null ? updatePfpFilePath.toAbsolutePath() : "unknown path",
                            e.getMessage(), e);
                    BaseResponse resp = new BaseResponse();
                    resp.setSuccess(false);
                    resp.setMessage("Server permission error: Unable to save profile picture. Please contact support.");
                    resp.setData(null);
                    return ResponseEntity.status(500).body(resp);
                } catch (IOException e) {
                    logger.error("IOException while saving profile picture to {}: {}",
                            updatePfpFilePath != null ? updatePfpFilePath.toAbsolutePath() : "unknown path",
                            e.getMessage(), e);
                    BaseResponse resp = new BaseResponse();
                    resp.setSuccess(false);
                    resp.setMessage("Failed to decode and save profile picture file: " + e.getMessage());
                    resp.setData(null);
                    return ResponseEntity.badRequest().body(resp);
                }
            }
            if (req.getPrivacyPublicName() != null) {
                registration.setPrivacyPublicName(req.getPrivacyPublicName());
            }
            if (req.getPrivacyPublicProfilePicture() != null) {
                registration.setPrivacyPublicProfilePicture(req.getPrivacyPublicProfilePicture());
            }
            registrationRepository.save(registration);
            BaseResponse resp = new BaseResponse();
            resp.setSuccess(true);
            resp.setMessage("Registration updated successfully");
            resp.setData(null);
            return ResponseEntity.ok(resp);
        } catch (Exception e) {
            BaseResponse resp = new BaseResponse();
            resp.setSuccess(false);
            resp.setMessage("Error updating registration: " + e.getMessage());
            return ResponseEntity.status(500).body(resp);
        }
    }

    @PostMapping("/registrations/{id}/pfp")
    @Transactional
    public ResponseEntity<BaseResponse> uploadProfilePicture(@PathVariable("id") Long id,
            @RequestParam("file") MultipartFile file,
            HttpServletRequest request) {
        try {
            // Reject if more than 1 file is uploaded
            if (request.getParts() != null) {
                long fileCount = request.getParts().stream().filter(p -> "file".equals(p.getName()) && p.getSize() > 0)
                        .count();
                if (fileCount > 1) {
                    BaseResponse resp = new BaseResponse();
                    resp.setSuccess(false);
                    resp.setMessage("Too many files uploaded. Only one file is allowed.");
                    resp.setData(null);
                    return ResponseEntity.badRequest().body(resp);
                }
            }
            // Find existing registration
            Optional<Registration> regOpt = registrationRepository.findById(id);
            if (!regOpt.isPresent()) {
                BaseResponse resp = new BaseResponse();
                resp.setSuccess(false);
                resp.setMessage("Registration not found");
                resp.setData(null);
                return ResponseEntity.badRequest().body(resp);
            }
            Registration registration = regOpt.get();
            // Upload profile picture file
            if (file == null || file.isEmpty() || !allowedExtensions.contains(file.getContentType())) {
                BaseResponse resp = new BaseResponse();
                resp.setSuccess(false);
                resp.setMessage("Invalid profile picture file");
                resp.setData(null);
                return ResponseEntity.badRequest().body(resp);
            }
            // Ensure upload directory exists
            Path uploadDir = Paths.get(UPLOAD_DIR);
            if (!Files.exists(uploadDir)) {
                logger.info("Creating upload directory: {}", uploadDir.toAbsolutePath());
                Files.createDirectories(uploadDir);
            }
            byte[] bytes = file.getBytes();
            Path path = Paths.get(UPLOAD_DIR, file.getOriginalFilename());
            logger.info("Attempting to save profile picture file to: {}", path.toAbsolutePath());
            Files.write(path, bytes);
            // Update registration profile picture URL
            logger.info("Successfully saved profile picture to: {}", path.toString());
            registration.setProfilePictureUrl(path.toString());
            registrationRepository.save(registration);
            BaseResponse resp = new BaseResponse();
            resp.setSuccess(true);
            resp.setMessage("Profile picture uploaded successfully");
            resp.setData(null);
            return ResponseEntity.ok(resp);
        } catch (ServletException | IOException e) {
            BaseResponse resp = new BaseResponse();
            resp.setSuccess(false);
            resp.setMessage("Error uploading profile picture: " + e.getMessage());
            return ResponseEntity.status(500).body(resp);
        }
    }

    @GetMapping("/registrations/{id}/pfp")
    public ResponseEntity<Resource> getProfilePicture(@PathVariable("id") Long id) {
        try {
            // Find existing registration
            Optional<Registration> regOpt = registrationRepository.findById(id);
            if (!regOpt.isPresent()) {
                return ResponseEntity.notFound().build();
            }
            Registration registration = regOpt.get();
            String pfpUrl = registration.getProfilePictureUrl();
            System.out.println("Profile picture URL: " + pfpUrl);
            // Serve image file if present
            if (pfpUrl != null && !pfpUrl.isEmpty()) {
                File pfpFile = new File(pfpUrl);
                if (pfpFile.exists() && pfpFile.isFile() && pfpFile.length() > 0) {
                    FileSystemResource resource = new FileSystemResource(pfpFile);
                    String contentType = null;
                    try {
                        Path p = pfpFile.toPath();
                        contentType = Files.probeContentType(p);
                    } catch (IOException ioe) {
                        // ignore and fallback
                    }
                    if (contentType == null) {
                        contentType = MediaType.APPLICATION_OCTET_STREAM_VALUE;
                    }
                    return ResponseEntity.ok()
                            .contentType(MediaType.parseMediaType(contentType))
                            .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + pfpFile.getName() + "\"")
                            .body(resource);
                }

                // Auto-heal invalid stored custom pfp reference and fallback to alt avatar.
                registration.setProfilePictureUrl("");
                registrationRepository.save(registration);
            }
            String altProfilePictureUrl = registration.getAltProfilePictureUrl();
            if (altProfilePictureUrl != null && !altProfilePictureUrl.isEmpty()) {
                HttpHeaders headers = new HttpHeaders();
                headers.set(HttpHeaders.LOCATION, altProfilePictureUrl);
                return new ResponseEntity<>(headers, HttpStatus.FOUND);
            }
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @DeleteMapping("/registrations/{id}/pfp")
    @Transactional
    public ResponseEntity<BaseResponse> deleteProfilePicture(@PathVariable("id") Long id) {
        try {
            // Find existing registration
            Optional<Registration> regOpt = registrationRepository.findById(id);
            if (!regOpt.isPresent()) {
                BaseResponse resp = new BaseResponse();
                resp.setSuccess(false);
                resp.setMessage("Registration not found");
                resp.setData(null);
                return ResponseEntity.badRequest().body(resp);
            }
            Registration registration = regOpt.get();
            // Delete profile picture file
            String pfpUrl = registration.getProfilePictureUrl();
            if (pfpUrl != null && !pfpUrl.isEmpty()) {
                File pfpFile = new File(pfpUrl);
                if (pfpFile.exists()) {
                    pfpFile.delete();
                }
            }
            // Update registration profile picture URL
            registration.setProfilePictureUrl("");
            registrationRepository.save(registration);
            BaseResponse resp = new BaseResponse();
            resp.setSuccess(true);
            resp.setMessage("Profile picture deleted successfully");
            resp.setData(null);
            return ResponseEntity.ok(resp);
        } catch (Exception e) {
            BaseResponse resp = new BaseResponse();
            resp.setSuccess(false);
            resp.setMessage("Error deleting profile picture: " + e.getMessage());
            return ResponseEntity.status(500).body(resp);
        }
    }

    // #endregion Registration
    // #region Login
    @PostMapping("/login")
    public ResponseEntity<BaseResponse> login(@RequestBody LoginRequest req,
            HttpServletRequest request) {
        try {
            // Find registration by email
            Optional<Registration> regOpt = registrationRepository.findByEmail(req.getEmail());
            if (!regOpt.isPresent()) {
                BaseResponse resp = new BaseResponse();
                resp.setSuccess(false);
                resp.setMessage("Invalid email or password");
                resp.setData(null);
                return ResponseEntity.badRequest().body(resp);
            }
            Registration reg = regOpt.get();
            // Verify password (validate stored hash first to avoid BCrypt 'bad salt'
            // exceptions)
            String storedHash = reg.getPasswordHash();
            if (storedHash == null || storedHash.isEmpty() || !storedHash.startsWith("$2")) {
                logger.warn("Invalid password hash format for user {}: {}", req.getEmail(), storedHash);
                BaseResponse resp = new BaseResponse();
                resp.setSuccess(false);
                resp.setMessage("Invalid email or password");
                resp.setData(null);
                return ResponseEntity.badRequest().body(resp);
            }
            try {
                if (!BCrypt.checkpw(req.getPassword(), storedHash)) {
                    BaseResponse resp = new BaseResponse();
                    resp.setSuccess(false);
                    resp.setMessage("Invalid email or password");
                    resp.setData(null);
                    return ResponseEntity.badRequest().body(resp);
                }
            } catch (IllegalArgumentException ex) {
                // This typically indicates a malformed salt/hash stored in DB
                logger.error("BCrypt.checkpw failed for {}: {}. Stored hash='{}'", req.getEmail(), ex.getMessage(),
                        storedHash);
                BaseResponse resp = new BaseResponse();
                resp.setSuccess(false);
                resp.setMessage("Invalid email or password");
                resp.setData(null);
                return ResponseEntity.badRequest().body(resp);
            }
            // Create HTTP session (automatically persisted to database)
            HttpSession httpSession = request.getSession(true);
            httpSession.setAttribute("userId", reg.getId());
            logger.info("LOGIN SUCCESS: User {} logged in. Session ID: {}", req.getEmail(), httpSession.getId());

            // Create response
            BaseResponse resp = new BaseResponse();
            resp.setSuccess(true);
            resp.setMessage("Login successful");
            resp.setData(reg);
            return ResponseEntity.ok(resp);
        } catch (Exception e) {
            BaseResponse resp = new BaseResponse();
            resp.setSuccess(false);
            resp.setMessage("Error during login: " + e.getMessage());
            resp.setData(null);
            return ResponseEntity.status(500).body(resp);
        }
    }

    @GetMapping("/logout")
    public ResponseEntity<BaseResponse> logout(HttpServletRequest request) {
        try {
            HttpSession session = request.getSession(false);
            if (session != null) {
                session.invalidate();
            }
            BaseResponse resp = new BaseResponse();
            resp.setSuccess(true);
            resp.setMessage("Logout successful");
            resp.setData(null);
            return ResponseEntity.ok(resp);
        } catch (Exception e) {
            BaseResponse resp = new BaseResponse();
            resp.setSuccess(false);
            resp.setMessage("Error during logout: " + e.getMessage());
            resp.setData(null);
            return ResponseEntity.status(500).body(resp);
        }
    }

    @GetMapping("/login/status")
    public ResponseEntity<BaseResponse> loginStatus(HttpServletRequest request) {
        try {
            HttpSession session = request.getSession(false);
            if (session == null || session.getAttribute("userId") == null) {
                BaseResponse resp = new BaseResponse();
                resp.setSuccess(false);
                resp.setMessage("No user is currently logged in");
                resp.setData(null);
                return ResponseEntity.status(401).body(resp);
            }
            Long userId = (Long) session.getAttribute("userId");
            Optional<Registration> regOpt = registrationRepository.findById(userId);
            Optional<Admin> adminOpt = adminRepository.findById(userId);
            if (!regOpt.isPresent() && !adminOpt.isPresent()) {
                BaseResponse resp = new BaseResponse();
                resp.setSuccess(false);
                resp.setMessage("User not found");
                resp.setData(null);
                return ResponseEntity.status(404).body(resp);
            }
            BaseResponse resp = new BaseResponse();
            resp.setSuccess(true);
            resp.setMessage("User is logged in");
            resp.setData(Collections.singletonMap("isAdmin", adminOpt.isPresent()));
            return ResponseEntity.ok(resp);
        } catch (Exception e) {
            BaseResponse resp = new BaseResponse();
            resp.setSuccess(false);
            resp.setMessage("Error checking login status: " + e.getMessage());
            resp.setData(null);
            return ResponseEntity.status(500).body(resp);
        }
    }

    @PostMapping("/login/forgotPassword")
    public ResponseEntity<BaseResponse> forgotPassword(@RequestBody ForgotPasswordRequest req) {
        try {
            // Find registration by email
            Optional<Registration> regOpt = registrationRepository.findByEmail(req.getEmail());
            if (!regOpt.isPresent()) {
                BaseResponse resp = new BaseResponse();
                resp.setSuccess(false);
                resp.setMessage("If the email exists, a password reset link has been sent");
                resp.setData(null);
                return ResponseEntity.ok(resp);
            }
            Registration reg = regOpt.get();
            // Generate password reset token and expiration
            String token = java.util.UUID.randomUUID().toString();
            Timestamp expiration = new Timestamp(System.currentTimeMillis() + 3600 * 1000); // 1 hour from now
            reg.setPasswordResetToken(token);
            reg.setTokenExpiry(expiration);
            registrationRepository.save(reg);
            // Send password reset email
            String resetLink = "https://ehacks.cs.siue.edu/resetPassword?token=" + reg.getPasswordResetToken()
                    + "&userId=" + reg.getId();
            emailService.sendEmail(reg.getEmail(), "siue.ehacks@gmail.com",
                    "To reset your password, please click the following link: " + resetLink,
                    "eHacks No Reply", "Admin Password Reset");
            // Create response
            BaseResponse resp = new BaseResponse();
            resp.setSuccess(true);
            resp.setMessage("If the email exists, a password reset link has been sent");
            resp.setData(null);
            return ResponseEntity.ok(resp);
        } catch (Exception e) {
            BaseResponse resp = new BaseResponse();
            resp.setSuccess(false);
            resp.setMessage("Error during forgot password: " + e.getMessage());
            resp.setData(null);
            return ResponseEntity.status(500).body(resp);
        }
    }

    @PostMapping("/login/resetPassword")
    @Transactional
    public ResponseEntity<BaseResponse> resetPassword(@RequestBody PasswordResetRequest req) {
        try {
            // Find registration by ID
            Optional<Registration> regOpt = registrationRepository.findById(Long.valueOf(req.getUserId()));
            if (!regOpt.isPresent()) {
                BaseResponse resp = new BaseResponse();
                resp.setSuccess(false);
                resp.setMessage("Invalid password reset request");
                resp.setData(null);
                return ResponseEntity.badRequest().body(resp);
            }
            Registration reg = regOpt.get();
            // Verify token and expiration
            if (!reg.getPasswordResetToken().equals(req.getResetToken())
                    || reg.getTokenExpiry().before(new Timestamp(System.currentTimeMillis()))) {
                BaseResponse resp = new BaseResponse();
                resp.setSuccess(false);
                resp.setMessage("Invalid or expired password reset token");
                resp.setData(null);
                return ResponseEntity.badRequest().body(resp);
            }
            // Update password
            String passwordHash = BCrypt.hashpw(req.getNewPassword(), BCrypt.gensalt());
            reg.setPasswordHash(passwordHash);
            // ClNumberFormatException and expiration
            reg.setPasswordResetToken(null);
            reg.setTokenExpiry(null);
            registrationRepository.save(reg);
            // Create response
            BaseResponse resp = new BaseResponse();
            resp.setSuccess(true);
            resp.setMessage("Password reset successful");
            resp.setData(null);
            return ResponseEntity.ok(resp);
        } catch (NumberFormatException e) {
            BaseResponse resp = new BaseResponse();
            resp.setSuccess(false);
            resp.setMessage("Error during password reset: " + e.getMessage());
            resp.setData(null);
            return ResponseEntity.status(500).body(resp);
        }
    }
    // #endregion Login

    // #region User
    @GetMapping("/user/me")
    public ResponseEntity<BaseResponse> getCurrentUser(HttpServletRequest request) {
        try {
            HttpSession session = request.getSession(false);
            if (session == null || session.getAttribute("userId") == null) {
                BaseResponse resp = new BaseResponse();
                resp.setSuccess(false);
                resp.setMessage("No user is currently logged in");
                resp.setData(null);
                return ResponseEntity.status(401).body(resp);
            }
            Long userId = (Long) session.getAttribute("userId");
            Optional<Registration> regOpt = registrationRepository.findById(userId);
            if (!regOpt.isPresent()) {
                BaseResponse resp = new BaseResponse();
                resp.setSuccess(false);
                resp.setMessage("User not found");
                resp.setData(null);
                return ResponseEntity.status(404).body(resp);
            }
            Registration reg = regOpt.get();
            BaseResponse resp = new BaseResponse();
            resp.setSuccess(true);
            resp.setMessage("Current user retrieved successfully");
            Map<String, Object> userData = new HashMap<>();
            userData.put("id", reg.getId());
            userData.put("email", reg.getEmail());
            userData.put("firstName", reg.getFirstName());
            userData.put("lastName", reg.getLastName());
            userData.put("school", reg.getSchool());
            userData.put("shirtSize", reg.getShirtSize());
            userData.put("schoolYear", reg.getSchoolYear());
            userData.put("major", reg.getMajor());
            userData.put("githubUsername", reg.getGithubUsername());
            userData.put("github_username", reg.getGithubUsername());
            userData.put("needsTransport", reg.getNeedsTransport());
            userData.put("allergies", reg.getAllergies());
            userData.put("privacyPublicName", reg.getPrivacyPublicName());
            userData.put("privacyPublicProfilePicture", reg.getPrivacyPublicProfilePicture());
            if (reg.getAltProfilePictureUrl() == null || reg.getAltProfilePictureUrl().isEmpty()) {
                // Generate alt profile image URL if not already set
                UserAltName userAltName = new UserAltName(registrationRepository);
                reg.setAltName(userAltName.getAltName());
                reg.setAltProfilePictureUrl(userAltName.getImageUrl());
                reg.setAltColorForeground(userAltName.getColorPair().foregroundHexCode);
                reg.setAltColorBackground(userAltName.getColorPair().backgroundHexCode);
                registrationRepository.save(reg);
            }
            if (reg.getProfilePictureUrl() == null || reg.getProfilePictureUrl().isEmpty()) {
                userData.put("profilePictureUrl", reg.getAltProfilePictureUrl());
            } else {
                userData.put("profilePictureUrl", reg.getProfilePictureUrl());
            }
            userData.put("altProfilePictureUrl", reg.getAltProfilePictureUrl());
            userData.put("altColorForeground", reg.getAltColorForeground());
            userData.put("altColorBackground", reg.getAltColorBackground());
            userData.put("altName", reg.getAltName());
            resp.setData(userData);
            return ResponseEntity.ok(resp);
        } catch (Exception e) {
            BaseResponse resp = new BaseResponse();
            resp.setSuccess(false);
            resp.setMessage("Error retrieving current user: " + e.getMessage());
            resp.setData(null);
            return ResponseEntity.status(500).body(resp);
        }
    }

    @GetMapping("/user/challenges")
    public ResponseEntity<BaseResponse> getUserChallenges(HttpServletRequest request) {
        try {
            HttpSession session = request.getSession(false);
            if (session == null || session.getAttribute("userId") == null) {
                BaseResponse resp = new BaseResponse();
                resp.setSuccess(false);
                resp.setMessage("No user is currently logged in");
                resp.setData(null);
                return ResponseEntity.status(401).body(resp);
            }
            Long userId = (Long) session.getAttribute("userId");
            List<ChallengeCompletionResponse> userChallenges = challengeCompletionRepository.findAllByUser_Id(userId);
            BaseResponse resp = new BaseResponse();
            resp.setSuccess(true);
            resp.setMessage("User challenges retrieved successfully");
            resp.setData(userChallenges);
            return ResponseEntity.ok(resp);
        } catch (Exception e) {
            BaseResponse resp = new BaseResponse();
            resp.setSuccess(false);
            resp.setMessage("Error retrieving user challenges: " + e.getMessage());
            resp.setData(null);
            return ResponseEntity.status(500).body(resp);
        }
    }

    @GetMapping("/user/team/challenges")
    public ResponseEntity<BaseResponse> getUserTeamChallenges(HttpServletRequest request) {
        try {
            HttpSession session = request.getSession(false);
            if (session == null || session.getAttribute("userId") == null) {
                BaseResponse resp = new BaseResponse();
                resp.setSuccess(false);
                resp.setMessage("No user is currently logged in");
                resp.setData(null);
                return ResponseEntity.status(401).body(resp);
            }

            Long userId = (Long) session.getAttribute("userId");
            TeamMember currentUserTeamMember = teamMemberRepository.findByUserId(userId);
            if (currentUserTeamMember == null || currentUserTeamMember.getTeam() == null) {
                BaseResponse resp = new BaseResponse();
                resp.setSuccess(true);
                resp.setMessage("User is not part of any team");
                resp.setData(Collections.emptyList());
                return ResponseEntity.ok(resp);
            }

            Long teamId = currentUserTeamMember.getTeam().getId();
            List<ChallengeCompletionResponse> teamChallenges = challengeCompletionRepository.findAllByTeam_Id(teamId);

            BaseResponse resp = new BaseResponse();
            resp.setSuccess(true);
            resp.setMessage("Team challenges retrieved successfully");
            resp.setData(teamChallenges);
            return ResponseEntity.ok(resp);
        } catch (Exception e) {
            BaseResponse resp = new BaseResponse();
            resp.setSuccess(false);
            resp.setMessage("Error retrieving team challenges: " + e.getMessage());
            resp.setData(null);
            return ResponseEntity.status(500).body(resp);
        }
    }

    @GetMapping("/user/team")
    public ResponseEntity<BaseResponse> getUserTeam(HttpServletRequest request) {
        try {
            HttpSession session = request.getSession(false);
            if (session == null || session.getAttribute("userId") == null) {
                BaseResponse resp = new BaseResponse();
                resp.setSuccess(false);
                resp.setMessage("No user is currently logged in");
                resp.setData(null);
                return ResponseEntity.status(401).body(resp);
            }
            Long userId = (Long) session.getAttribute("userId");
            TeamMember teamMember = teamMemberRepository.findByUserId(userId);
            if (teamMember == null) {
                BaseResponse resp = new BaseResponse();
                resp.setSuccess(true);
                resp.setMessage("User is not part of any team");
                resp.setData(null);
                return ResponseEntity.ok(resp);
            }
            Team team = teamMember.getTeam();
            Map<Long, Integer> judgePointsByTeamId = buildFinalJudgePointsByTeamId();
            List<Team> sortedTeams = sortTeamsByDisplayedPoints(teamRepository.findAll(), judgePointsByTeamId);
            int rank = rankForTeamId(team.getId(), sortedTeams);
            Team displayTeam = copyTeamForDisplay(team, judgePointsByTeamId, rank);
            BaseResponse resp = new BaseResponse();
            resp.setSuccess(true);
            resp.setMessage("User team retrieved successfully");
            resp.setData(displayTeam);
            return ResponseEntity.ok(resp);
        } catch (Exception e) {
            BaseResponse resp = new BaseResponse();
            resp.setSuccess(false);
            resp.setMessage("Error retrieving user team: " + e.getMessage());
            resp.setData(null);
            return ResponseEntity.status(500).body(resp);
        }
    }

    @GetMapping("/user/teamMember")
    public ResponseEntity<BaseResponse> getUserTeamMember(HttpServletRequest request) {
        try {
            HttpSession session = request.getSession(false);
            if (session == null || session.getAttribute("userId") == null) {
                BaseResponse resp = new BaseResponse();
                resp.setSuccess(false);
                resp.setMessage("No user is currently logged in");
                resp.setData(null);
                return ResponseEntity.status(401).body(resp);
            }
            Long userId = (Long) session.getAttribute("userId");
            TeamMember teamMember = teamMemberRepository.findByUserId(userId);
            if (teamMember == null) {
                BaseResponse resp = new BaseResponse();
                resp.setSuccess(true);
                resp.setMessage("User is not part of any team");
                resp.setData(null);
                return ResponseEntity.ok(resp);
            }
            BaseResponse resp = new BaseResponse();
            resp.setSuccess(true);
            resp.setMessage("User team member retrieved successfully");
            resp.setData(teamMember);
            return ResponseEntity.ok(resp);
        } catch (Exception e) {
            BaseResponse resp = new BaseResponse();
            resp.setSuccess(false);
            resp.setMessage("Error retrieving user team member: " + e.getMessage());
            resp.setData(null);
            return ResponseEntity.status(500).body(resp);
        }
    }

    @GetMapping("/user/requestPasswordReset")
    public ResponseEntity<BaseResponse> requestPasswordReset(HttpServletRequest request) {
        try {
            HttpSession session = request.getSession(false);
            if (session == null || session.getAttribute("userId") == null) {
                BaseResponse resp = new BaseResponse();
                resp.setSuccess(false);
                resp.setMessage("No user is currently logged in");
                resp.setData(null);
                return ResponseEntity.status(401).body(resp);
            }
            Long userId = (Long) session.getAttribute("userId");
            Optional<Registration> regOpt = registrationRepository.findById(userId);
            if (!regOpt.isPresent()) {
                BaseResponse resp = new BaseResponse();
                resp.setSuccess(false);
                resp.setMessage("User not found");
                resp.setData(null);
                return ResponseEntity.status(404).body(resp);
            }
            Registration reg = regOpt.get();
            // Generate password reset token and expiration
            String token = java.util.UUID.randomUUID().toString();
            Timestamp expiration = new Timestamp(System.currentTimeMillis() + 3600 * 1000); // 1 hour from now
            reg.setPasswordResetToken(token);
            reg.setTokenExpiry(expiration);
            registrationRepository.save(reg);
            // Send password reset email
            String resetLink = "https://ehacks.cs.siue.edu/resetPassword?token=" + reg.getPasswordResetToken()
                    + "&userId=" + reg.getId();
            emailService.sendEmail(reg.getEmail(), "siue.ehacks@gmail.com",
                    "To reset your password, please click the following link: " + resetLink,
                    "eHacks No Reply", "Admin Password Reset");
            // Create response
            BaseResponse resp = new BaseResponse();
            resp.setSuccess(true);
            resp.setMessage("Password reset link has been sent to your email");
            resp.setData(null);
            return ResponseEntity.ok(resp);
        } catch (Exception e) {
            BaseResponse resp = new BaseResponse();
            resp.setSuccess(false);
            resp.setMessage("Error requesting password reset: " + e.getMessage());
            resp.setData(null);
            return ResponseEntity.status(500).body(resp);
        }
    }

    // #endregion User
    // #region Event Details
    @GetMapping("/eventDetails")
    public ResponseEntity<BaseResponse> getEventDetails() {
        try {
            // Get event details (assuming only one row exists)
            List<EventDetails> eventDetailsList = eventDetailsRepository.findAll();
            EventDetails eventDetails = eventDetailsList.isEmpty() ? null : eventDetailsList.get(0);
            // Create response
            BaseResponse resp = new BaseResponse();
            resp.setSuccess(true);
            resp.setMessage("Event details retrieved successfully");
            resp.setData(eventDetails);
            return ResponseEntity.ok(resp);
        } catch (Exception e) {
            BaseResponse resp = new BaseResponse();
            resp.setSuccess(false);
            resp.setMessage("Error retrieving event details: " + e.getMessage());
            resp.setData(null);
            return ResponseEntity.status(500).body(resp);
        }
    }

    @PutMapping("/eventDetails")
    @Transactional
    public ResponseEntity<BaseResponse> updateEventDetails(@RequestBody EventDetails req,
            HttpServletRequest request) {
        try {
            // verify admin permissions
            if (!adminVerify.checkForPermission(request, AdminPermissionsTypes.MANAGE_EVENT_DETAILS).getSuccess()) {
                BaseResponse resp = new BaseResponse();
                resp.setSuccess(false);
                resp.setMessage("Insufficient permissions to update event details");
                resp.setData(null);
                return ResponseEntity.badRequest().body(resp);
            }
            // Get existing event details (assuming only one row exists)
            List<EventDetails> eventDetailsList = eventDetailsRepository.findAll();
            EventDetails eventDetails = eventDetailsList.isEmpty() ? new EventDetails() : eventDetailsList.get(0);
            // Update fields and save
            if (req.getEventStartDate() != null) {
                eventDetails.setEventStartDate(req.getEventStartDate());
            }
            if (req.getEventEndDate() != null) {
                eventDetails.setEventEndDate(req.getEventEndDate());
            }
            if (req.getEventLocation() != null) {
                eventDetails.setEventLocation(req.getEventLocation());
            }
            if (req.getEventHost() != null) {
                eventDetails.setEventHost(req.getEventHost());
            }
            eventDetailsRepository.save(eventDetails);
            BaseResponse resp = new BaseResponse();
            resp.setSuccess(true);
            resp.setMessage("Event details updated successfully");
            resp.setData(null);
            return ResponseEntity.ok(resp);
        } catch (Exception e) {
            BaseResponse resp = new BaseResponse();
            resp.setSuccess(false);
            resp.setMessage("Error updating event details: " + e.getMessage());
            return ResponseEntity.status(500).body(resp);
        }
    }

    // #endregion Event Details
    // #region Schedule
    @GetMapping("/schedule")
    public ResponseEntity<BaseResponse> getSchedule() {
        try {
            // Get all events sorted by start time
            List<ScheduleEvent> events = scheduleRepository
                    .findAll(org.springframework.data.domain.Sort.by("eventStartTime").ascending());
            // Create response
            BaseResponse resp = new BaseResponse();
            resp.setSuccess(true);
            resp.setMessage("Schedule events retrieved successfully");
            resp.setData(events);
            return ResponseEntity.ok(resp);
        } catch (Exception e) {
            BaseResponse resp = new BaseResponse();
            resp.setSuccess(false);
            resp.setMessage("Error retrieving schedule events: " + e.getMessage());
            resp.setData(Collections.emptyList());
            return ResponseEntity.status(500).body(resp);
        }
    }

    @PostMapping("/schedule")
    @Transactional
    public ResponseEntity<BaseResponse> addScheduleEvent(@RequestBody ScheduleCreateRequest req,
            HttpServletRequest request) {
        try {
            // verify admin permissions
            if (!adminVerify.checkForPermission(request, AdminPermissionsTypes.MANAGE_EVENT_SCHEDULE).getSuccess()) {
                BaseResponse resp = new BaseResponse();
                resp.setSuccess(false);
                resp.setMessage("Insufficient permissions to add schedule event");
                resp.setData(null);
                return ResponseEntity.badRequest().body(resp);
            }
            // Verify req data
            if (req.getEventName() == null || req.getEventStartTime() == null) {
                BaseResponse resp = new BaseResponse();
                resp.setSuccess(false);
                resp.setMessage("Invalid schedule event data");
                resp.setData(null);
                return ResponseEntity.badRequest().body(resp);
            }
            // Verify that event name is not empty
            if (req.getEventName().trim().isEmpty()) {
                BaseResponse resp = new BaseResponse();
                resp.setSuccess(false);
                resp.setMessage("Event name cannot be empty");
                resp.setData(null);
                return ResponseEntity.badRequest().body(resp);
            }
            // Check if event overlaps other events
            List<ScheduleEvent> existingEvents = scheduleRepository.findAll();
            for (ScheduleEvent event : existingEvents) {
                if (req.getEventStartTime().equals(event.getEventStartTime())) {
                    BaseResponse resp = new BaseResponse();
                    resp.setSuccess(false);
                    resp.setMessage("Event overlaps with existing event: " + event.getEventName());
                    resp.setData(null);
                    return ResponseEntity.badRequest().body(resp);
                }
            }
            // Create and save new schedule event
            ScheduleEvent newEvent = new ScheduleEvent();
            newEvent.setEventName(req.getEventName());
            newEvent.setEventStartTime(req.getEventStartTime());
            scheduleRepository.save(newEvent);
            // Create response
            BaseResponse resp = new BaseResponse();
            resp.setSuccess(true);
            resp.setMessage("Schedule event created successfully");
            resp.setData(null);
            return ResponseEntity.ok(resp);
        } catch (Exception e) {
            BaseResponse resp = new BaseResponse();
            resp.setSuccess(false);
            resp.setMessage("Error creating schedule event: " + e.getMessage());
            return ResponseEntity.status(500).body(resp);
        }
    }

    @PutMapping("/schedule")
    @Transactional
    public ResponseEntity<BaseResponse> updateScheduleEvent(@RequestBody ScheduleUpdateRequest req) {
        try {
            // Verify req data
            if (req.getEventId() == null) {
                BaseResponse resp = new BaseResponse();
                resp.setSuccess(false);
                resp.setMessage("Invalid schedule event data");
                resp.setData(null);
                return ResponseEntity.badRequest().body(resp);
            }
            // Find existing event
            Optional<ScheduleEvent> eventOpt = scheduleRepository.findById(req.getEventId());
            if (!eventOpt.isPresent()) {
                BaseResponse resp = new BaseResponse();
                resp.setSuccess(false);
                resp.setMessage("Schedule event not found");
                resp.setData(null);
                return ResponseEntity.badRequest().body(resp);
            }
            // Update event fields and save
            ScheduleEvent event = eventOpt.get();
            if (req.getEventName() != null) {
                event.setEventName(req.getEventName());
            }
            if (req.getEventStartTime() != null) {
                event.setEventStartTime(req.getEventStartTime());
            }
            scheduleRepository.save(event);
            BaseResponse resp = new BaseResponse();
            resp.setSuccess(true);
            resp.setMessage("Schedule event updated successfully");
            resp.setData(null);
            return ResponseEntity.ok(resp);
        } catch (Exception e) {
            BaseResponse resp = new BaseResponse();
            resp.setSuccess(false);
            resp.setMessage("Error updating schedule event: " + e.getMessage());
            return ResponseEntity.status(500).body(resp);
        }
    }

    @DeleteMapping("/schedule")
    @Transactional
    public ResponseEntity<BaseResponse> deleteScheduleEvent(@RequestBody Map<String, Long> req) {
        try {
            Long eventId = req.get("eventId");
            if (eventId == null) {
                BaseResponse resp = new BaseResponse();
                resp.setSuccess(false);
                resp.setMessage("Invalid schedule event data");
                resp.setData(null);
                return ResponseEntity.badRequest().body(resp);
            }
            scheduleRepository.deleteById(eventId);
            BaseResponse resp = new BaseResponse();
            resp.setSuccess(true);
            resp.setMessage("Schedule event deleted successfully");
            resp.setData(null);
            return ResponseEntity.ok(resp);
        } catch (Exception e) {
            BaseResponse resp = new BaseResponse();
            resp.setSuccess(false);
            resp.setMessage("Error deleting schedule event: " + e.getMessage());
            return ResponseEntity.status(500).body(resp);
        }
    }

    // #endregion Schedule
    // #region Sponsors
    @GetMapping("/sponsors")
    public ResponseEntity<BaseResponse> listSponsors() {
        // Get all sponsors
        List<Sponsor> sponsors = sponsorRepository.findAll();
        // Placeholder implementation
        BaseResponse resp = new BaseResponse();
        resp.setSuccess(true);
        resp.setMessage("Sponsors retrieved successfully");
        resp.setData(sponsors);
        return ResponseEntity.ok(resp);
    }

    @PostMapping("/sponsors")
    @Transactional
    public ResponseEntity<BaseResponse> addSponsor(@RequestBody SponsorCreateRequest sponsor) {
        try {
            // Verify sponsor data
            if (sponsor.getName() == null || sponsor.getName().trim().isEmpty()
                    || sponsor.getLevel() == null || sponsor.getLevel() < 0
                    || sponsor.getLogoUrl() == null || sponsor.getLogoUrl().trim().isEmpty()
                    || sponsor.getWebsite() == null || sponsor.getWebsite().trim().isEmpty()) {
                BaseResponse resp = new BaseResponse();
                resp.setSuccess(false);
                resp.setMessage("Invalid sponsor data");
                resp.setData(null);
                return ResponseEntity.badRequest().body(resp);
            }
            Sponsor newSponsor = new Sponsor();
            newSponsor.setSponsorName(sponsor.getName());
            newSponsor.setSponsorLevel(sponsor.getLevel());
            newSponsor.setSponsorLogoUrl(sponsor.getLogoUrl());
            newSponsor.setWebsiteUrl(sponsor.getWebsite());
            sponsorRepository.save(newSponsor);
            BaseResponse resp = new BaseResponse();
            resp.setSuccess(true);
            resp.setMessage("Sponsor added successfully");
            resp.setData(null);
            return ResponseEntity.ok(resp);
        } catch (Exception e) {
            BaseResponse resp = new BaseResponse();
            resp.setSuccess(false);
            resp.setMessage("Error adding sponsor: " + e.getMessage());
            resp.setData(null);
            return ResponseEntity.status(500).body(resp);
        }
    }

    @PutMapping("/sponsors")
    @Transactional
    public ResponseEntity<BaseResponse> updateSponsor(@RequestBody SponsorUpdateRequest sponsor) {
        try {
            // Verify sponsor data
            if (sponsor.getSponsorId() == null
                    || sponsor.getName() == null || sponsor.getName().trim().isEmpty()
                    || sponsor.getLevel() == null || sponsor.getLevel() < 0
                    || sponsor.getLogoUrl() == null || sponsor.getLogoUrl().trim().isEmpty()
                    || sponsor.getWebsite() == null || sponsor.getWebsite().trim().isEmpty()) {
                BaseResponse resp = new BaseResponse();
                resp.setSuccess(false);
                resp.setMessage("Invalid sponsor data");
                resp.setData(null);
                return ResponseEntity.badRequest().body(resp);
            }
            Optional<Sponsor> existingSponsorOpt = sponsorRepository.findById(sponsor.getSponsorId());
            if (!existingSponsorOpt.isPresent()) {
                BaseResponse resp = new BaseResponse();
                resp.setSuccess(false);
                resp.setMessage("Sponsor not found");
                resp.setData(null);
                return ResponseEntity.badRequest().body(resp);
            }
            Sponsor existingSponsor = existingSponsorOpt.get();
            existingSponsor.setSponsorName(sponsor.getName());
            existingSponsor.setSponsorLevel(sponsor.getLevel());
            existingSponsor.setSponsorLogoUrl(sponsor.getLogoUrl());
            existingSponsor.setWebsiteUrl(sponsor.getWebsite());
            sponsorRepository.save(existingSponsor);
            BaseResponse resp = new BaseResponse();
            resp.setSuccess(true);
            resp.setMessage("Sponsor updated successfully");
            resp.setData(null);
            return ResponseEntity.ok(resp);
        } catch (Exception e) {
            BaseResponse resp = new BaseResponse();
            resp.setSuccess(false);
            resp.setMessage("Error updating sponsor: " + e.getMessage());
            resp.setData(null);
            return ResponseEntity.status(500).body(resp);
        }
    }

    @DeleteMapping("/sponsors")
    @Transactional
    public ResponseEntity<BaseResponse> deleteSponsor(@RequestBody SponsorDeleteRequest req) {
        try {
            // Verify sponsor data
            if (req.getSponsorId() == null) {
                BaseResponse resp = new BaseResponse();
                resp.setSuccess(false);
                resp.setMessage("Invalid sponsor data");
                resp.setData(null);
                return ResponseEntity.badRequest().body(resp);
            }
            // Delete sponsor
            sponsorRepository.deleteById(req.getSponsorId());
            BaseResponse resp = new BaseResponse();
            resp.setSuccess(true);
            resp.setMessage("Sponsor deleted successfully");
            resp.setData(null);
            return ResponseEntity.ok(resp);
        } catch (Exception e) {
            BaseResponse resp = new BaseResponse();
            resp.setSuccess(false);
            resp.setMessage("Error deleting sponsor: " + e.getMessage());
            resp.setData(null);
            return ResponseEntity.status(500).body(resp);
        }
    }

    // #endregion Sponsors
    // #region Shirt Sizes
    @GetMapping("/shirtSizes")
    public ResponseEntity<BaseResponse> listShirtSizes() {
        try {
            List<ShirtSize> shirtSizes = shirtSizeRepository.findAll();
            BaseResponse resp = new BaseResponse();
            resp.setSuccess(true);
            resp.setMessage("Shirt sizes retrieved successfully");
            resp.setData(shirtSizes);
            return ResponseEntity.ok(resp);
        } catch (Exception e) {
            BaseResponse resp = new BaseResponse();
            resp.setSuccess(false);
            resp.setMessage("Error retrieving shirt sizes: " + e.getMessage());
            resp.setData(Collections.emptyList());
            return ResponseEntity.status(500).body(resp);
        }
    }

    @PutMapping("/shirtSizes/{sizeId}")
    @Transactional
    public ResponseEntity<BaseResponse> updateShirtSizeAmount(@PathVariable("sizeId") Byte sizeId,
            @RequestBody Map<String, Integer> body) {
        try {
            Integer newAmount = body.get("sizeAmount");
            if (newAmount == null || newAmount < 0) {
                BaseResponse resp = new BaseResponse();
                resp.setSuccess(false);
                resp.setMessage("Invalid shirt size amount");
                resp.setData(null);
                return ResponseEntity.badRequest().body(resp);
            }

            Optional<ShirtSize> shirtSizeOpt = shirtSizeRepository.findBySizeId(sizeId);
            if (!shirtSizeOpt.isPresent()) {
                BaseResponse resp = new BaseResponse();
                resp.setSuccess(false);
                resp.setMessage("Shirt size not found");
                resp.setData(null);
                return ResponseEntity.badRequest().body(resp);
            }

            ShirtSize shirtSize = shirtSizeOpt.get();
            shirtSize.setSizeAmount(newAmount.shortValue());
            shirtSizeRepository.save(shirtSize);

            BaseResponse resp = new BaseResponse();
            resp.setSuccess(true);
            resp.setMessage("Shirt size amount updated successfully");
            resp.setData(shirtSize);
            return ResponseEntity.ok(resp);
        } catch (Exception e) {
            BaseResponse resp = new BaseResponse();
            resp.setSuccess(false);
            resp.setMessage("Error updating shirt size amount: " + e.getMessage());
            resp.setData(null);
            return ResponseEntity.status(500).body(resp);
        }
    }

    // #endregion Shirt Sizes
    // #region FAQ
    @GetMapping("/faq")
    public ResponseEntity<BaseResponse> getFaq() {
        // Get all FAQ questions
        List<FaqQuestion> faqQuestions = faqQuestionRepository.findAll();
        // Placeholder implementation
        BaseResponse resp = new BaseResponse();
        resp.setSuccess(true);
        resp.setMessage("FAQ retrieved successfully");
        resp.setData(faqQuestions);
        return ResponseEntity.ok(resp);
    }

    @PostMapping("/faq")
    @Transactional
    public ResponseEntity<BaseResponse> addFaqQuestion(@RequestBody FaqQuestionCreateRequest faqQuestion) {
        try {
            // Verify FAQ question data
            if (faqQuestion.getQuestionText() == null || faqQuestion.getQuestionText().trim().isEmpty()
                    || faqQuestion.getAnswerText() == null || faqQuestion.getAnswerText().trim().isEmpty()) {
                BaseResponse resp = new BaseResponse();
                resp.setSuccess(false);
                resp.setMessage("Invalid FAQ question data");
                resp.setData(null);
                return ResponseEntity.badRequest().body(resp);
            }
            FaqQuestion newFaqQuestion = new FaqQuestion();
            newFaqQuestion.setQuestionText(faqQuestion.getQuestionText());
            newFaqQuestion.setAnswerText(faqQuestion.getAnswerText());
            faqQuestionRepository.save(newFaqQuestion);
            BaseResponse resp = new BaseResponse();
            resp.setSuccess(true);
            resp.setMessage("FAQ question added successfully");
            resp.setData(null);
            return ResponseEntity.ok(resp);
        } catch (Exception e) {
            BaseResponse resp = new BaseResponse();
            resp.setSuccess(false);
            resp.setMessage("Error adding FAQ question: " + e.getMessage());
            resp.setData(null);
            return ResponseEntity.status(500).body(resp);
        }
    }

    @PutMapping("/faq")
    @Transactional
    public ResponseEntity<BaseResponse> updateFaqQuestion(@RequestBody FaqQuestionUpdateRequest faqQuestion) {
        try {
            // Verify FAQ question data
            if (faqQuestion.getQuestionId() == null
                    || faqQuestion.getQuestionText() == null || faqQuestion.getQuestionText().trim().isEmpty()
                    || faqQuestion.getAnswerText() == null || faqQuestion.getAnswerText().trim().isEmpty()) {
                BaseResponse resp = new BaseResponse();
                resp.setSuccess(false);
                resp.setMessage("Invalid FAQ question data");
                resp.setData(null);
                return ResponseEntity.badRequest().body(resp);
            }
            Optional<FaqQuestion> existingFaqOpt = faqQuestionRepository.findById(faqQuestion.getQuestionId());
            if (!existingFaqOpt.isPresent()) {
                BaseResponse resp = new BaseResponse();
                resp.setSuccess(false);
                resp.setMessage("FAQ question not found");
                resp.setData(null);
                return ResponseEntity.badRequest().body(resp);
            }
            FaqQuestion existingFaq = existingFaqOpt.get();
            existingFaq.setQuestionText(faqQuestion.getQuestionText());
            existingFaq.setAnswerText(faqQuestion.getAnswerText());
            faqQuestionRepository.save(existingFaq);
            BaseResponse resp = new BaseResponse();
            resp.setSuccess(true);
            resp.setMessage("FAQ question updated successfully");
            resp.setData(null);
            return ResponseEntity.ok(resp);
        } catch (Exception e) {
            BaseResponse resp = new BaseResponse();
            resp.setSuccess(false);
            resp.setMessage("Error updating FAQ question: " + e.getMessage());
            resp.setData(null);
            return ResponseEntity.status(500).body(resp);
        }
    }

    @DeleteMapping("/faq")
    @Transactional
    public ResponseEntity<BaseResponse> deleteFaqQuestion(@RequestBody FaqQuestionDeleteRequest req) {
        try {
            Long questionId = req.getQuestionId();
            if (questionId == null) {
                BaseResponse resp = new BaseResponse();
                resp.setSuccess(false);
                resp.setMessage("Invalid FAQ question data");
                resp.setData(null);
                return ResponseEntity.badRequest().body(resp);
            }
            faqQuestionRepository.deleteById(questionId);
            BaseResponse resp = new BaseResponse();
            resp.setSuccess(true);
            resp.setMessage("FAQ question deleted successfully");
            resp.setData(null);
            return ResponseEntity.ok(resp);
        } catch (Exception e) {
            BaseResponse resp = new BaseResponse();
            resp.setSuccess(false);
            resp.setMessage("Error deleting FAQ question: " + e.getMessage());
            resp.setData(null);
            return ResponseEntity.status(500).body(resp);
        }
    }

    // #endregion FAQ
    // #region Admin
    @PostMapping("/admins/login")
    public ResponseEntity<BaseResponse> adminLogin(@RequestBody LoginRequest req,
            HttpServletRequest request) {
        // Find admin by email
        Admin admin = adminRepository.findByEmail(req.getEmail());
        if (admin == null) {
            BaseResponse resp = new BaseResponse();
            resp.setSuccess(false);
            resp.setMessage("Invalid email or password");
            resp.setData(null);
            return ResponseEntity.badRequest().body(resp);
        }
        // Verify password
        if (!BCrypt.checkpw(req.getPassword(), admin.getPasswordHash())) {
            BaseResponse resp = new BaseResponse();
            resp.setSuccess(false);
            resp.setMessage("Invalid email or password");
            resp.setData(null);
            return ResponseEntity.badRequest().body(resp);
        }
        // Create HTTP session (automatically persisted to database)
        HttpSession httpSession = request.getSession(true);
        httpSession.setAttribute("userId", admin.getAdminId());
        // Create response
        BaseResponse resp = new BaseResponse();
        resp.setSuccess(true);
        resp.setMessage("Admin login successful");
        resp.setData(null);
        return ResponseEntity.ok(resp);
    }

    @GetMapping("/admins/logout")
    public ResponseEntity<BaseResponse> adminLogout(HttpServletRequest request) {
        // Invalidate HTTP session
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        // Create response
        BaseResponse resp = new BaseResponse();
        resp.setSuccess(true);
        resp.setMessage("Admin logout successful");
        resp.setData(null);
        return ResponseEntity.ok(resp);
    }

    @GetMapping("/admins/me")
    public ResponseEntity<BaseResponse> getCurrentAdmin(HttpServletRequest request) {
        // Get current admin from session
        HttpSession httpSession = request.getSession(false);
        if (httpSession == null || httpSession.getAttribute("userId") == null) {
            BaseResponse resp = new BaseResponse();
            resp.setSuccess(false);
            resp.setMessage("Unauthorized");
            resp.setData(null);
            return ResponseEntity.status(401).body(resp);
        }
        System.out.println("Getting admin with ID: " + httpSession.getAttribute("userId"));
        Admin admin = adminRepository.findByAdminId((Long) httpSession.getAttribute("userId"));
        if (admin == null) {
            BaseResponse resp = new BaseResponse();
            resp.setSuccess(false);
            resp.setMessage("Admin not found");
            resp.setData(null);
            return ResponseEntity.status(404).body(resp);
        }
        // combine permissions from roles
        AdminPermissions permissions = admin.getPermissionSummary();
        admin.setPermissionsObject(permissions);
        // Placeholder implementation
        BaseResponse resp = new BaseResponse();
        resp.setSuccess(true);
        resp.setMessage("Current admin retrieved successfully");
        resp.setData(admin);
        return ResponseEntity.ok(resp);
    }

    @GetMapping(value = "/admins/challenge-explanations", produces = MediaType.TEXT_HTML_VALUE)
    public ResponseEntity<String> getChallengeExplanationsDocument(HttpServletRequest request) {
        HttpSession httpSession = request.getSession(false);
        if (httpSession == null || httpSession.getAttribute("userId") == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .contentType(MediaType.TEXT_PLAIN)
                    .body("Unauthorized");
        }

        Admin admin = adminRepository.findByAdminId((Long) httpSession.getAttribute("userId"));
        if (admin == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .contentType(MediaType.TEXT_PLAIN)
                    .body("Unauthorized");
        }

        try {
            ClassPathResource resource = new ClassPathResource("protected-docs/CHALLENGE_EXPLANATIONS.html");
            if (!resource.exists()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .contentType(MediaType.TEXT_PLAIN)
                        .body("Challenge explanations document not found");
            }

            String html = new String(resource.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.TEXT_HTML);
            headers.setCacheControl("no-store, no-cache, must-revalidate, max-age=0");
            return new ResponseEntity<>(html, headers, HttpStatus.OK);
        } catch (IOException ex) {
            logger.error("Failed to load challenge explanations document", ex);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .contentType(MediaType.TEXT_PLAIN)
                    .body("Failed to load challenge explanations document");
        }
    }

    @GetMapping("/admins/{userId}/permissions")
    public ResponseEntity<BaseResponse> getAdminPermissions(@PathVariable("userId") Integer userId,
            HttpServletRequest request) {
        // Verify current admin permissions to view other admin permissions
        HttpSession httpSession = request.getSession(false);
        if (httpSession == null || httpSession.getAttribute("userId") == null) {
            BaseResponse resp = new BaseResponse();
            resp.setSuccess(false);
            resp.setMessage("Unauthorized to view admin permissions");
            resp.setData(null);
            return ResponseEntity.status(401).body(resp);
        }
        Admin currentAdmin = adminRepository.findByAdminId((Long) httpSession.getAttribute("userId"));
        if (!currentAdmin.getPermissionsObject().manageAdmins.viewAdmins) {
            BaseResponse resp = new BaseResponse();
            resp.setSuccess(false);
            resp.setMessage("Insufficient permissions to view admin permissions");
            resp.setData(null);
            return ResponseEntity.status(403).body(resp);
        }
        // Search for admin permissions by userId
        Admin admin = adminRepository.findByAdminId(userId.longValue());
        if (admin == null) {
            BaseResponse resp = new BaseResponse();
            resp.setSuccess(false);
            resp.setMessage("Admin not found");
            resp.setData(null);
            return ResponseEntity.badRequest().body(resp);
        }
        // Get admin permissions
        AdminPermissions permissions = admin.getPermissionSummary();
        // Placeholder implementation
        BaseResponse resp = new BaseResponse();
        resp.setSuccess(true);
        resp.setMessage("Admin permissions retrieved successfully");
        resp.setData(permissions);
        return ResponseEntity.ok(resp);
    }

    @GetMapping("/admins")
    public ResponseEntity<BaseResponse> listAdmins(HttpServletRequest request) {
        // Verify current admin permissions to view admins
        HttpSession httpSession = request.getSession(false);
        if (httpSession == null || httpSession.getAttribute("userId") == null) {
            BaseResponse resp = new BaseResponse();
            resp.setSuccess(false);
            resp.setMessage("Unauthorized to view admins");
            resp.setData(null);
            return ResponseEntity.status(401).body(resp);
        }
        Admin currentAdmin = adminRepository.findByAdminId((Long) httpSession.getAttribute("userId"));
        if (!currentAdmin.getPermissionsObject().manageAdmins.viewAdmins) {
            BaseResponse resp = new BaseResponse();
            resp.setSuccess(false);
            resp.setMessage("Insufficient permissions to view admins");
            resp.setData(null);
            return ResponseEntity.status(403).body(resp);
        }
        // Get all admins
        List<Admin> admins = adminRepository.findAll();
        // Placeholder implementation
        BaseResponse resp = new BaseResponse();
        resp.setSuccess(true);
        resp.setMessage("Admins retrieved successfully");
        resp.setData(admins);
        return ResponseEntity.ok(resp);
    }

    @GetMapping("/admins/teams/challenges/completions")
    public ResponseEntity<BaseResponse> getAdminTeamChallengeCompletions(HttpServletRequest request) {
        try {
            HttpSession httpSession = request.getSession(false);
            if (httpSession == null || httpSession.getAttribute("userId") == null) {
                return ResponseEntity.status(401).body(errorResponse("Unauthorized"));
            }

            Admin currentAdmin = adminRepository.findByAdminId((Long) httpSession.getAttribute("userId"));
            if (currentAdmin == null) {
                return ResponseEntity.status(401).body(errorResponse("Unauthorized"));
            }

            List<Map<String, Object>> teamRows = new ArrayList<>();
            for (Team team : teamRepository.findAllByOrderByTotalPointsDesc()) {
                List<Map<String, Object>> memberRows = new ArrayList<>();
                for (TeamMemberResponse member : teamMemberRepository.findByTeamId(team.getId())) {
                    Map<String, Object> memberRow = new HashMap<>();
                    memberRow.put("userId", member.getUserId());
                    memberRow.put("firstName", member.getFirstName());
                    memberRow.put("lastName", member.getLastName());
                    memberRow.put("isCaptain", Boolean.TRUE.equals(member.getIsCaptain()));
                    memberRow.put("isViceCaptain", Boolean.TRUE.equals(member.getIsViceCaptain()));
                    memberRow.put("completedChallenges", sortedChallengeCompletionsForUser(member.getUserId()));
                    memberRows.add(memberRow);
                }

                Map<String, Object> teamRow = new HashMap<>();
                teamRow.put("teamId", team.getId());
                teamRow.put("teamName", team.getName());
                teamRow.put("members", memberRows);
                teamRows.add(teamRow);
            }

            return ResponseEntity.ok(okResponse("Team challenge completions retrieved successfully", teamRows));
        } catch (Exception e) {
            return ResponseEntity.status(500)
                    .body(errorResponse("Error retrieving team challenge completions: " + e.getMessage()));
        }
    }

    @GetMapping("/admins/placements")
    public ResponseEntity<BaseResponse> getAdminPlacements(HttpServletRequest request) {
        try {
            Admin currentAdmin = getCurrentAdminFromSession(request);
            if (currentAdmin == null) {
                return ResponseEntity.status(401).body(errorResponse("Unauthorized"));
            }

            Map<Long, Integer> judgePointsByTeamId = buildFinalJudgePointsByTeamId();
            boolean hasSavedOrder = hasSavedPlacementOrder(teamRepository.findAll());
            List<Team> orderedTeams = orderedTeamsForPlacements(judgePointsByTeamId);

            Map<String, Object> data = new HashMap<>();
            data.put("hasSavedOrder", hasSavedOrder);
            data.put("placements", buildPlacementRows(orderedTeams, judgePointsByTeamId));
            return ResponseEntity.ok(okResponse("Placements retrieved successfully", data));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(errorResponse("Error retrieving placements: " + e.getMessage()));
        }
    }

    @PutMapping("/admins/placements/order")
    @Transactional
    public ResponseEntity<BaseResponse> saveAdminPlacementsOrder(@RequestBody List<Map<String, Object>> placements,
            HttpServletRequest request) {
        try {
            Admin currentAdmin = getCurrentAdminFromSession(request);
            if (currentAdmin == null) {
                return ResponseEntity.status(401).body(errorResponse("Unauthorized"));
            }

            if (placements == null || placements.isEmpty()) {
                return ResponseEntity.badRequest().body(errorResponse("Placements payload is required"));
            }

            List<Team> allTeams = teamRepository.findAll();
            if (allTeams.size() != placements.size()) {
                return ResponseEntity.badRequest().body(errorResponse("Placements payload must include all teams"));
            }

            Map<Long, Team> teamsById = allTeams.stream().collect(Collectors.toMap(Team::getId, team -> team));
            Set<Long> seenTeamIds = new HashSet<>();
            Set<Integer> seenPlacements = new HashSet<>();

            for (Map<String, Object> row : placements) {
                Long teamId = parsePlacementLong(row.get("teamId"));
                Integer placement = parsePlacementInt(row.get("placement"));

                if (teamId == null || placement == null || placement <= 0) {
                    return ResponseEntity.badRequest()
                            .body(errorResponse("Each placement row must include valid teamId and placement"));
                }
                if (!teamsById.containsKey(teamId)) {
                    return ResponseEntity.badRequest().body(errorResponse("One or more team IDs are invalid"));
                }
                if (!seenTeamIds.add(teamId)) {
                    return ResponseEntity.badRequest().body(errorResponse("Duplicate team IDs are not allowed"));
                }
                if (!seenPlacements.add(placement)) {
                    return ResponseEntity.badRequest().body(errorResponse("Duplicate placements are not allowed"));
                }

                teamsById.get(teamId).setRank(placement);
            }

            if (seenPlacements.size() != allTeams.size()) {
                return ResponseEntity.badRequest().body(errorResponse("Placements must be unique and contiguous"));
            }

            for (int placement = 1; placement <= allTeams.size(); placement++) {
                if (!seenPlacements.contains(placement)) {
                    return ResponseEntity.badRequest().body(errorResponse("Placements must be unique and contiguous"));
                }
            }

            teamRepository.saveAll(new ArrayList<>(teamsById.values()));

            Map<Long, Integer> judgePointsByTeamId = buildFinalJudgePointsByTeamId();
            List<Team> orderedTeams = orderedTeamsForPlacements(judgePointsByTeamId);

            Map<String, Object> data = new HashMap<>();
            data.put("hasSavedOrder", true);
            data.put("placements", buildPlacementRows(orderedTeams, judgePointsByTeamId));
            return ResponseEntity.ok(okResponse("Placements order saved successfully", data));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(errorResponse("Error saving placements order: " + e.getMessage()));
        }
    }

    @GetMapping("/admins/placements/{teamId}/comments")
    public ResponseEntity<BaseResponse> getAdminPlacementComments(@PathVariable("teamId") Long teamId,
            HttpServletRequest request) {
        try {
            Admin currentAdmin = getCurrentAdminFromSession(request);
            if (currentAdmin == null) {
                return ResponseEntity.status(401).body(errorResponse("Unauthorized"));
            }

            Team team = teamRepository.findById(teamId).orElse(null);
            if (team == null) {
                return ResponseEntity.badRequest().body(errorResponse("Team not found"));
            }

            List<JudgeSubmission> submissions = judgeSubmissionRepository
                    .findByTeamIdAndIsDraftFalseOrderBySubmittedAtDesc(teamId);

            Set<Long> judgeIds = submissions.stream()
                    .map(JudgeSubmission::getJudgeId)
                    .filter(id -> id != null)
                    .collect(Collectors.toSet());

            Map<Long, String> judgeNameById = judgeRepository.findAllById(judgeIds).stream()
                    .collect(Collectors.toMap(Judge::getId, Judge::getName));

            List<Map<String, Object>> comments = new ArrayList<>();
            for (JudgeSubmission submission : submissions) {
                String commentText = submission.getComments();
                if (commentText == null || commentText.trim().isEmpty()) {
                    continue;
                }

                Map<String, Object> row = new HashMap<>();
                row.put("judgeId", submission.getJudgeId());
                row.put("judgeName", judgeNameById.getOrDefault(submission.getJudgeId(), "Unknown Judge"));
                row.put("submittedAt", submission.getSubmittedAt());
                row.put("comments", commentText.trim());
                row.put("totalPoints", safePoints(submission.getTotalPoints()));
                comments.add(row);
            }

            Map<String, Object> data = new HashMap<>();
            data.put("teamId", team.getId());
            data.put("teamName", team.getName());
            data.put("comments", comments);
            return ResponseEntity.ok(okResponse("Placement comments retrieved successfully", data));
        } catch (Exception e) {
            return ResponseEntity.status(500)
                    .body(errorResponse("Error retrieving placement comments: " + e.getMessage()));
        }
    }

    @PostMapping("/admins")
    @Transactional
    public ResponseEntity<BaseResponse> createAdmin(@RequestBody AdminCreateRequest req, HttpServletRequest request) {
        try {
            // Verify session adminId matches req adminId
            HttpSession httpSession = request.getSession(false);
            if (httpSession == null || httpSession.getAttribute("userId") == null ||
                    !httpSession.getAttribute("userId").toString()
                            .equals(req.getAdminId().toString())) {
                BaseResponse resp = new BaseResponse();
                resp.setSuccess(false);
                resp.setMessage("Unauthorized to create admin");
                resp.setData(null);
                return ResponseEntity.status(401).body(resp);
            }
            // Check admin permissions
            Admin existingAdmin = adminRepository
                    .findByAdminId((Long) httpSession.getAttribute("userId"));
            if (existingAdmin == null || !existingAdmin.getPermissionsObject().manageAdmins.createAdmins) {
                BaseResponse resp = new BaseResponse();
                resp.setSuccess(false);
                resp.setMessage("Insufficient permissions to create admin");
                resp.setData((existingAdmin != null) ? existingAdmin.getPermissionsObject() : null);
                return ResponseEntity.status(403).body(resp);
            }
            // Verify req data
            if (req.getEmail() == null || req.getEmail().trim().isEmpty()
                    || req.getPermissions() == null) {
                BaseResponse resp = new BaseResponse();
                resp.setSuccess(false);
                resp.setMessage("Invalid admin data");
                resp.setData(null);
                return ResponseEntity.badRequest().body(resp);
            }
            Admin newAdmin = new Admin();
            newAdmin.setEmail(req.getEmail());
            newAdmin.setPasswordHash(BCrypt.hashpw(req.getPassword(), BCrypt.gensalt()));
            newAdmin.setPermissionsObject(req.getPermissions());
            newAdmin.setChangedPassword(false);
            adminRepository.save(newAdmin);
            BaseResponse resp = new BaseResponse();
            resp.setSuccess(true);
            resp.setMessage("Admin created successfully");
            resp.setData(null);
            return ResponseEntity.ok(resp);
        } catch (Exception e) {
            BaseResponse resp = new BaseResponse();
            resp.setSuccess(false);
            resp.setMessage("Error creating admin: " + e.getMessage());
            resp.setData(null);
            return ResponseEntity.status(500).body(resp);
        }
    }

    @PutMapping("/admins")
    @Transactional
    public ResponseEntity<BaseResponse> updateAdmin(@RequestBody AdminUpdateRequest req,
            HttpServletRequest request) {
        try {
            // Verify session adminId matches req adminId
            HttpSession httpSession = request.getSession(false);
            if (httpSession == null || httpSession.getAttribute("userId") == null ||
                    !httpSession.getAttribute("userId").toString()
                            .equals(req.getAdminId().toString())) {
                BaseResponse resp = new BaseResponse();
                resp.setSuccess(false);
                resp.setMessage("Unauthorized to update admin");
                resp.setData(null);
                return ResponseEntity.status(401).body(resp);
            }
            // Check admin permissions
            Admin existingAdmin = adminRepository.findByAdminId(req.getAdminId());
            if (existingAdmin == null || !existingAdmin.getPermissionsObject().manageAdmins.updateAdmins) {
                BaseResponse resp = new BaseResponse();
                resp.setSuccess(false);
                resp.setMessage("Insufficient permissions to update admin");
                resp.setData((existingAdmin != null) ? existingAdmin.getPermissionsObject() : null);
                return ResponseEntity.status(403).body(resp);
            }
            // Verify req data
            if (req.getAdminId() == null
                    || req.getEmail() == null || req.getEmail().trim().isEmpty() ||
                    req.getUserId() == null || req.getUserId().toString().isEmpty() || req.getPermissions() == null) {
                BaseResponse resp = new BaseResponse();
                resp.setSuccess(false);
                resp.setMessage("Invalid admin data");
                resp.setData(null);
                return ResponseEntity.badRequest().body(resp);
            }
            Admin adminToUpdate = adminRepository.findByAdminId(req.getAdminId());
            if (adminToUpdate == null) {
                BaseResponse resp = new BaseResponse();
                resp.setSuccess(false);
                resp.setMessage("Admin not found");
                resp.setData(null);
                return ResponseEntity.badRequest().body(resp);
            }
            adminToUpdate.setEmail(req.getEmail());
            adminToUpdate.setPermissionsObject(req.getPermissions());
            adminRepository.save(adminToUpdate);
            BaseResponse resp = new BaseResponse();
            resp.setSuccess(true);
            resp.setMessage("Admin updated successfully");
            resp.setData(null);
            return ResponseEntity.ok(resp);
        } catch (Exception e) {
            BaseResponse resp = new BaseResponse();
            resp.setSuccess(false);
            resp.setMessage("Error updating admin: " + e.getMessage());
            resp.setData(null);
            return ResponseEntity.status(500).body(resp);
        }
    }

    @DeleteMapping("/admins")
    @Transactional
    public ResponseEntity<BaseResponse> deleteAdmin(@RequestBody AdminDeleteRequest req,
            HttpServletRequest request) {
        try {
            Long adminIdToDelete = req.getAdminId();
            if (adminIdToDelete == null) {
                BaseResponse resp = new BaseResponse();
                resp.setSuccess(false);
                resp.setMessage("Invalid admin data");
                resp.setData(null);
                return ResponseEntity.badRequest().body(resp);
            }
            // Verify session adminId matches req adminId
            HttpSession httpSession = request.getSession(false);
            if (httpSession == null || httpSession.getAttribute("userId") == null ||
                    !httpSession.getAttribute("userId").toString()
                            .equals(adminIdToDelete.toString())) {
                BaseResponse resp = new BaseResponse();
                resp.setSuccess(false);
                resp.setMessage("Unauthorized to delete admin");
                resp.setData(null);
                return ResponseEntity.status(401).body(resp);
            }
            // Check admin permissions
            Admin existingAdmin = adminRepository.findByAdminId(adminIdToDelete);
            if (existingAdmin == null || !existingAdmin.getPermissionsObject().manageAdmins.deleteAdmins) {
                BaseResponse resp = new BaseResponse();
                resp.setSuccess(false);
                resp.setMessage("Insufficient permissions to delete admin");
                resp.setData((existingAdmin != null) ? existingAdmin.getPermissionsObject() : null);
                return ResponseEntity.status(403).body(resp);
            }
            // Delete admin
            adminRepository.deleteById(adminIdToDelete);
            BaseResponse resp = new BaseResponse();
            resp.setSuccess(true);
            resp.setMessage("Admin deleted successfully");
            resp.setData(null);
            return ResponseEntity.ok(resp);
        } catch (Exception e) {
            BaseResponse resp = new BaseResponse();
            resp.setSuccess(false);
            resp.setMessage("Error deleting admin: " + e.getMessage());
            resp.setData(null);
            return ResponseEntity.status(500).body(resp);
        }
    }

    @GetMapping("admins/{userId}/invite")
    public ResponseEntity<BaseResponse> sendAdminInvite(@PathVariable Integer userId,
            HttpServletRequest request) {
        try {
            // Verify current admin permissions to create admins
            HttpSession httpSession = request.getSession(false);
            if (httpSession == null || httpSession.getAttribute("userId") == null) {
                BaseResponse resp = new BaseResponse();
                resp.setSuccess(false);
                resp.setMessage("Unauthorized to create admins or send invites");
                resp.setData(null);
                return ResponseEntity.status(401).body(resp);
            }
            Admin currentAdmin = adminRepository.findByAdminId((Long) httpSession.getAttribute("userId"));
            if (!currentAdmin.getPermissionsObject().manageAdmins.createAdmins) {
                BaseResponse resp = new BaseResponse();
                resp.setSuccess(false);
                resp.setMessage("Insufficient permissions to create admins or send invites");
                resp.setData(currentAdmin.getPermissionsObject());
                return ResponseEntity.status(403).body(resp);
            }
            // Find admin by userId
            Admin adminToInvite = adminRepository.findByAdminId(userId.longValue());
            if (adminToInvite == null) {
                BaseResponse resp = new BaseResponse();
                resp.setSuccess(false);
                resp.setMessage("Admin not found");
                resp.setData(null);
                return ResponseEntity.badRequest().body(resp);
            }
            // Send invite email
            emailService.sendEmail(adminToInvite.getEmail(), "siue.ehacks@gmail.com",
                    "You are invited to be an admin, navigate to the https://ehacks.cs.siue.edu/admin/login and use this email: "
                            + adminToInvite.getEmail()
                            + ". Once filling in the email, click forgot password to be sent a reset link.",
                    "eHacks No Reply", "Admin Invitation");
            BaseResponse resp = new BaseResponse();
            resp.setSuccess(true);
            resp.setMessage("Admin invite sent successfully");
            resp.setData(null);
            return ResponseEntity.ok(resp);
        } catch (Exception e) {
            BaseResponse resp = new BaseResponse();
            resp.setSuccess(false);
            resp.setMessage("Error sending admin invite: " + e.getMessage());
            resp.setData(null);
            return ResponseEntity.status(500).body(resp);
        }
    }

    @PostMapping("/admins/forgotPassword")
    public ResponseEntity<BaseResponse> sendAdminPasswordReset(@RequestBody ForgotPasswordRequest req) {
        try {
            // Find admin by email
            Admin admin = adminRepository.findByEmail(req.getEmail());
            if (admin == null) {
                BaseResponse resp = new BaseResponse();
                resp.setSuccess(false);
                resp.setMessage("Admin not found");
                resp.setData(null);
                return ResponseEntity.badRequest().body(resp);
            }
            // Generate password reset token
            admin.generatePasswordResetToken();
            adminRepository.save(admin);
            // Send password reset email
            String resetLink = "https://ehacks.cs.siue.edu/admin/resetPassword?token=" + admin.getPasswordResetToken()
                    + "&userId=" + admin.getAdminId();
            emailService.sendEmail(admin.getEmail(), "siue.ehacks@gmail.com",
                    "To reset your password, please click the following link: " + resetLink,
                    "eHacks No Reply", "Admin Password Reset");
            BaseResponse resp = new BaseResponse();
            resp.setSuccess(true);
            resp.setMessage("Admin password reset email sent successfully");
            resp.setData(null);
            return ResponseEntity.ok(resp);
        } catch (Exception e) {
            BaseResponse resp = new BaseResponse();
            resp.setSuccess(false);
            resp.setMessage("Error sending admin password reset email: " + e.getMessage());
            resp.setData(null);
            return ResponseEntity.status(500).body(resp);
        }
    }

    @PostMapping("/admins/resetPassword")
    @Transactional
    public ResponseEntity<BaseResponse> resetAdminPassword(@RequestBody PasswordResetRequest req) {
        try {
            // Find admin by userId
            Admin admin = adminRepository.findByAdminId(Long.valueOf(req.getUserId()));
            if (admin == null) {
                BaseResponse resp = new BaseResponse();
                resp.setSuccess(false);
                resp.setMessage("Admin not found");
                resp.setData(null);
                return ResponseEntity.badRequest().body(resp);
            }
            // Verify reset token
            if (admin.getPasswordResetToken() == null ||
                    !admin.getPasswordResetToken().equals(req.getResetToken()) ||
                    admin.getTokenExpiry() == null
                    || admin.getTokenExpiry().before(new Timestamp(System.currentTimeMillis()))) {
                BaseResponse resp = new BaseResponse();
                resp.setSuccess(false);
                resp.setMessage("Invalid or expired reset token");
                resp.setData(null);
                return ResponseEntity.badRequest().body(resp);
            }
            // Update password
            admin.setPasswordHash(BCrypt.hashpw(req.getNewPassword(), BCrypt.gensalt()));
            admin.setChangedPassword(true);
            // Clear reset token
            admin.setPasswordResetToken(null);
            admin.setTokenExpiry(null);
            adminRepository.save(admin);
            // Send email confirmation
            emailService.sendEmail(admin.getEmail(), "siue.ehacks@gmail.com",
                    "Your admin password has been successfully reset.",
                    "eHacks No Reply", "Admin Password Reset Confirmation");
            BaseResponse resp = new BaseResponse();
            resp.setSuccess(true);
            resp.setMessage("Admin password reset successfully");
            resp.setData(null);
            return ResponseEntity.ok(resp);
        } catch (NumberFormatException e) {
            BaseResponse resp = new BaseResponse();
            resp.setSuccess(false);
            resp.setMessage("Error resetting admin password: " + e.getMessage());
            resp.setData(null);
            return ResponseEntity.status(500).body(resp);
        }
    }

    // #endregion Admin
    // #region Admin Roles
    @GetMapping("/admin/roles")
    public ResponseEntity<BaseResponse> listAdminRoles(HttpServletRequest request) {
        try {
            // Verify current admin permissions
            HttpSession httpSession = request.getSession(false);
            if (httpSession == null || httpSession.getAttribute("userId") == null) {
                BaseResponse resp = new BaseResponse();
                resp.setSuccess(false);
                resp.setMessage("Unauthorized to view admin permissions");
                resp.setData(null);
                return ResponseEntity.status(401).body(resp);
            }
            Admin currentAdmin = adminRepository.findByAdminId((Long) httpSession.getAttribute("userId"));
            if (!currentAdmin.getPermissionsObject().manageAdmins.viewAdminRoles) {
                BaseResponse resp = new BaseResponse();
                resp.setSuccess(false);
                resp.setMessage("Insufficient permissions to view admin roles");
                resp.setData(currentAdmin.getPermissionsObject());
                return ResponseEntity.status(403).body(resp);
            }
            // Get all admin roles
            List<AdminRole> roles = adminRoleRepository.findAll();
            // Create response
            BaseResponse resp = new BaseResponse();
            resp.setSuccess(true);
            resp.setMessage("Admin roles retrieved successfully");
            resp.setData(roles);
            return ResponseEntity.ok(resp);
        } catch (Exception e) {
            BaseResponse resp = new BaseResponse();
            resp.setSuccess(false);
            resp.setMessage("Error retrieving admin roles: " + e.getMessage());
            resp.setData(Collections.emptyList());
            return ResponseEntity.status(500).body(resp);
        }
    }

    @PostMapping("/admin/roles")
    @Transactional
    public ResponseEntity<BaseResponse> createAdminRole(@RequestBody AdminRoleCreateRequest req,
            HttpServletRequest request) {
        try {
            // Verify current admin permissions
            HttpSession httpSession = request.getSession(false);
            if (httpSession == null || httpSession.getAttribute("userId") == null) {
                BaseResponse resp = new BaseResponse();
                resp.setSuccess(false);
                resp.setMessage("Unauthorized to create admin roles");
                resp.setData(null);
                return ResponseEntity.status(401).body(resp);
            }
            Admin currentAdmin = adminRepository.findByAdminId((Long) httpSession.getAttribute("userId"));
            if (!currentAdmin.getPermissionsObject().manageAdmins.createAdminRoles) {
                BaseResponse resp = new BaseResponse();
                resp.setSuccess(false);
                resp.setMessage("Insufficient permissions to create admin roles");
                resp.setData(currentAdmin.getPermissionsObject());
                return ResponseEntity.status(403).body(resp);
            }
            // Verify req data
            if (req.getRoleName() == null || req.getRoleName().trim().isEmpty()
                    || req.getPermissions() == null) {
                BaseResponse resp = new BaseResponse();
                resp.setSuccess(false);
                resp.setMessage("Invalid admin role data");
                resp.setData(null);
                return ResponseEntity.badRequest().body(resp);
            }
            AdminRole newRole = new AdminRole();
            newRole.setRoleName(req.getRoleName());
            newRole.setPermissionsObject(req.getPermissions());
            adminRoleRepository.save(newRole);
            BaseResponse resp = new BaseResponse();
            resp.setSuccess(true);
            resp.setMessage("Admin role created successfully");
            resp.setData(newRole);
            return ResponseEntity.ok(resp);
        } catch (Exception e) {
            BaseResponse resp = new BaseResponse();
            resp.setSuccess(false);
            resp.setMessage("Error creating admin role: " + e.getMessage());
            resp.setData(null);
            return ResponseEntity.status(500).body(resp);
        }
    }

    @PutMapping("/admin/roles")
    @Transactional
    public ResponseEntity<BaseResponse> updateAdminRole(@RequestBody AdminRoleUpdateRequest req,
            HttpServletRequest request) {
        try {
            // verify current admin permissions
            HttpSession httpSession = request.getSession(false);
            if (httpSession == null || httpSession.getAttribute("userId") == null) {
                BaseResponse resp = new BaseResponse();
                resp.setSuccess(false);
                resp.setMessage("Unauthorized to update admin roles");
                resp.setData(null);
                return ResponseEntity.status(401).body(resp);
            }
            Admin currentAdmin = adminRepository.findByAdminId((Long) httpSession.getAttribute("userId"));
            if (!currentAdmin.getPermissionsObject().manageAdmins.updateAdminRoles) {
                BaseResponse resp = new BaseResponse();
                resp.setSuccess(false);
                resp.setMessage("Insufficient permissions to update admin roles");
                resp.setData(currentAdmin.getPermissionsObject());
                return ResponseEntity.status(403).body(resp);
            }
            // Verify req data
            if (req.getRoleId() == null
                    || req.getRoleName() == null || req.getRoleName().trim().isEmpty()
                    || req.getPermissions() == null) {
                BaseResponse resp = new BaseResponse();
                resp.setSuccess(false);
                resp.setMessage("Invalid admin role data");
                resp.setData(null);
                return ResponseEntity.badRequest().body(resp);
            }
            Optional<AdminRole> existingRoleOpt = adminRoleRepository.findById(req.getRoleId());
            if (!existingRoleOpt.isPresent()) {
                BaseResponse resp = new BaseResponse();
                resp.setSuccess(false);
                resp.setMessage("Admin role not found");
                resp.setData(null);
                return ResponseEntity.badRequest().body(resp);
            }
            AdminRole existingRole = existingRoleOpt.get();
            existingRole.setRoleName(req.getRoleName());
            existingRole.setPermissionsObject(req.getPermissions());
            adminRoleRepository.save(existingRole);
            BaseResponse resp = new BaseResponse();
            resp.setSuccess(true);
            resp.setMessage("Admin role updated successfully");
            resp.setData(existingRole);
            return ResponseEntity.ok(resp);
        } catch (Exception e) {
            BaseResponse resp = new BaseResponse();
            resp.setSuccess(false);
            resp.setMessage("Error updating admin role: " + e.getMessage());
            resp.setData(null);
            return ResponseEntity.status(500).body(resp);
        }
    }

    @DeleteMapping("/admin/roles")
    @Transactional
    public ResponseEntity<BaseResponse> deleteAdminRole(@RequestBody AdminRoleDeleteRequest req,
            HttpServletRequest request) {
        try {
            // verify current admin permissions
            HttpSession httpSession = request.getSession(false);
            if (httpSession == null || httpSession.getAttribute("userId") == null) {
                BaseResponse resp = new BaseResponse();
                resp.setSuccess(false);
                resp.setMessage("Unauthorized to delete admin roles");
                resp.setData(null);
                return ResponseEntity.status(401).body(resp);
            }
            Admin currentAdmin = adminRepository.findByAdminId((Long) httpSession.getAttribute("userId"));
            if (!currentAdmin.getPermissionsObject().manageAdmins.deleteAdminRoles) {
                BaseResponse resp = new BaseResponse();
                resp.setSuccess(false);
                resp.setMessage("Insufficient permissions to delete admin roles");
                resp.setData(currentAdmin.getPermissionsObject());
                return ResponseEntity.status(403).body(resp);
            }
            // Verify req data
            if (req.getRoleId() == null) {
                BaseResponse resp = new BaseResponse();
                resp.setSuccess(false);
                resp.setMessage("Invalid admin role data");
                resp.setData(null);
                return ResponseEntity.badRequest().body(resp);
            }
            // Delete admin role
            adminRoleRepository.deleteById(req.getRoleId());
            BaseResponse resp = new BaseResponse();
            resp.setSuccess(true);
            resp.setMessage("Admin role deleted successfully");
            resp.setData(null);
            return ResponseEntity.ok(resp);
        } catch (Exception e) {
            BaseResponse resp = new BaseResponse();
            resp.setSuccess(false);
            resp.setMessage("Error deleting admin role: " + e.getMessage());
            resp.setData(null);
            return ResponseEntity.status(500).body(resp);
        }
    }

    // #endregion Admin Roles
    // #region Mail
    @PostMapping("/sendEmail")
    public ResponseEntity<BaseResponse> sendEmail(@RequestBody EmailRequest req) {
        try {
            // Create email template and send email
            String emailTemplate = "<html><body style='font-family: Arial, sans-serif;'>" +
                    "<h2>New Contact Form Submission</h2>" +
                    "<p><strong>From:</strong> " + req.getName() + " (" + req.getSenderEmail() + ")</p>" +
                    "<p><strong>Subject:</strong> " + req.getSubject() + "</p>" +
                    "<hr>" +
                    "<p><strong>Message:</strong></p>" +
                    "<p>" + req.getMessage().replace("\n", "<br>") + "</p>" +
                    "</body></html>";
            emailService.sendEmail("siue.ehacks@gmail.com", req.getSenderEmail(), emailTemplate, req.getName(),
                    req.getSubject());
            BaseResponse resp = new BaseResponse();
            resp.setSuccess(true);
            resp.setMessage("Email sent successfully");
            resp.setData(null);
            return ResponseEntity.ok(resp);
        } catch (Exception e) {
            BaseResponse resp = new BaseResponse();
            resp.setSuccess(false);
            resp.setMessage("Error sending email: " + e.getMessage());
            resp.setData(null);
            return ResponseEntity.status(500).body(resp);
        }
    }

    @PostMapping("/admins/announcements/participants")
    public ResponseEntity<BaseResponse> sendAnnouncementToParticipants(@RequestBody AdminAnnouncementRequest req,
            HttpServletRequest request) {
        try {
            HttpSession httpSession = request.getSession(false);
            if (httpSession == null || httpSession.getAttribute("userId") == null) {
                BaseResponse resp = new BaseResponse();
                resp.setSuccess(false);
                resp.setMessage("Unauthorized to send announcements");
                resp.setData(null);
                return ResponseEntity.status(401).body(resp);
            }

            Admin currentAdmin = adminRepository.findByAdminId((Long) httpSession.getAttribute("userId"));
            if (currentAdmin == null || currentAdmin.getPermissionSummary() == null
                    || currentAdmin.getPermissionSummary().manageRegistrations == null
                    || !Boolean.TRUE
                            .equals(currentAdmin.getPermissionSummary().manageRegistrations.editRegistrations)) {
                BaseResponse resp = new BaseResponse();
                resp.setSuccess(false);
                resp.setMessage("Insufficient permissions to send announcements");
                resp.setData(null);
                return ResponseEntity.status(403).body(resp);
            }

            if (req.getSubject() == null || req.getSubject().trim().isEmpty()
                    || req.getMessage() == null || req.getMessage().trim().isEmpty()) {
                BaseResponse resp = new BaseResponse();
                resp.setSuccess(false);
                resp.setMessage("Subject and message are required");
                resp.setData(null);
                return ResponseEntity.badRequest().body(resp);
            }

            if (req.getRecipientEmails() == null || req.getRecipientEmails().isEmpty()) {
                BaseResponse resp = new BaseResponse();
                resp.setSuccess(false);
                resp.setMessage("At least one recipient email must be selected");
                resp.setData(null);
                return ResponseEntity.badRequest().body(resp);
            }

            Set<String> selectedEmails = new HashSet<>();
            for (String email : req.getRecipientEmails()) {
                if (email != null && !email.trim().isEmpty()) {
                    selectedEmails.add(email.trim().toLowerCase());
                }
            }

            if (selectedEmails.isEmpty()) {
                BaseResponse resp = new BaseResponse();
                resp.setSuccess(false);
                resp.setMessage("At least one valid recipient email must be selected");
                resp.setData(null);
                return ResponseEntity.badRequest().body(resp);
            }

            List<Registration> registrations = registrationRepository.findAll();
            Set<String> matchedRecipientEmails = new HashSet<>();
            for (Registration registration : registrations) {
                if (registration == null || registration.getEmail() == null
                        || registration.getEmail().trim().isEmpty()) {
                    continue;
                }
                String normalizedRegistrationEmail = registration.getEmail().trim().toLowerCase();
                if (!selectedEmails.contains(normalizedRegistrationEmail)) {
                    continue;
                }
                matchedRecipientEmails.add(registration.getEmail().trim());
            }

            if (matchedRecipientEmails.isEmpty()) {
                BaseResponse resp = new BaseResponse();
                resp.setSuccess(false);
                resp.setMessage("No matching participant emails were found for the selected recipients");
                resp.setData(null);
                return ResponseEntity.badRequest().body(resp);
            }

            emailService.sendEmailWithBcc(List.copyOf(matchedRecipientEmails), "siue.ehacks@gmail.com",
                    req.getMessage(),
                    "eHacks Admin", req.getSubject());

            BaseResponse resp = new BaseResponse();
            resp.setSuccess(true);
            resp.setMessage("Announcement sent successfully");
            resp.setData(Map.of("sentCount", matchedRecipientEmails.size()));
            return ResponseEntity.ok(resp);
        } catch (Exception e) {
            BaseResponse resp = new BaseResponse();
            resp.setSuccess(false);
            resp.setMessage("Error sending announcement: " + e.getMessage());
            resp.setData(null);
            return ResponseEntity.status(500).body(resp);
        }
    }

    // #endregion Mail
    // #region Images
    @GetMapping("/images/{imageName}")
    public ResponseEntity<byte[]> getImage(@PathVariable("imageName") String imageName) {
        try {
            // Load image from file system
            Path imagePath = Paths.get(System.getProperty("user.dir"), "/eHacks-2025").resolve(imageName).normalize();
            File imageFile = imagePath.toFile();
            if (!imageFile.exists() || !imageFile.isFile()) {
                logger.warn("Image not found: {}", imageName);
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(null);
            }

            logger.info("Serving image: {}", imageName);
            byte[] bytes = Files.readAllBytes(imagePath);

            HttpHeaders headers = new HttpHeaders();
            // Determine content type based on file extension
            String filename = imageFile.getName().toLowerCase();
            if (filename.endsWith(".jpg") || filename.endsWith(".jpeg")) {
                headers.setContentType(MediaType.IMAGE_JPEG);
            } else if (filename.endsWith(".png")) {
                headers.setContentType(MediaType.IMAGE_PNG);
            } else if (filename.endsWith(".gif")) {
                headers.setContentType(MediaType.IMAGE_GIF);
            } else if (filename.endsWith(".webp")) {
                headers.setContentType(MediaType.valueOf("image/webp"));
            } else if (filename.endsWith(".svg")) {
                headers.setContentType(MediaType.valueOf("image/svg+xml"));
            } else if (filename.endsWith(".heic")) {
                headers.setContentType(MediaType.valueOf("image/heic"));
            } else {
                headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
            }

            return new ResponseEntity<>(bytes, headers, HttpStatus.OK);
        } catch (IOException e) {
            logger.error("Error serving image: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(null);
        }
    }

    @GetMapping("/images")
    public ResponseEntity<BaseResponse> listImages() {
        try {
            // List all image files in the images directory
            Path imagesDir = Paths.get(System.getProperty("user.dir"), "/eHacks-2025").normalize();
            System.out.println("Images directory: " + imagesDir.toString());
            if (!Files.exists(imagesDir) || !Files.isDirectory(imagesDir)) {
                BaseResponse resp = new BaseResponse();
                resp.setSuccess(false);
                resp.setMessage("Images directory not found");
                resp.setData(Collections.emptyList());
                return ResponseEntity.status(404).body(resp);
            }
            List<String> imageFiles = Files.list(imagesDir)
                    .filter(Files::isRegularFile)
                    .map(path -> path.getFileName().toString())
                    .collect(Collectors.toList());
            BaseResponse resp = new BaseResponse();
            resp.setSuccess(true);
            resp.setMessage("Image list retrieved successfully");
            resp.setData(imageFiles);
            return ResponseEntity.ok(resp);
        } catch (IOException e) {
            BaseResponse resp = new BaseResponse();
            resp.setSuccess(false);
            resp.setMessage("Error listing images: " + e.getMessage());
            resp.setData(Collections.emptyList());
            return ResponseEntity.status(500).body(resp);
        }
    }

    // #endregion Images
    // #region Team
    @GetMapping("/teams/{teamId}/rank")
    public ResponseEntity<BaseResponse> getTeamRank(@PathVariable("teamId") Long teamId) {
        try {
            // Find team by ID
            Team team = teamRepository.findById(teamId).orElse(null);
            if (team == null) {
                BaseResponse resp = new BaseResponse();
                resp.setSuccess(false);
                resp.setMessage("Team not found");
                resp.setData(null);
                return ResponseEntity.badRequest().body(resp);
            }
            Map<Long, Integer> judgePointsByTeamId = buildFinalJudgePointsByTeamId();
            List<Team> sortedTeams = sortTeamsByDisplayedPoints(teamRepository.findAll(), judgePointsByTeamId);
            int rank = rankForTeamId(team.getId(), sortedTeams);
            BaseResponse resp = new BaseResponse();
            resp.setSuccess(true);
            resp.setMessage("Team rank retrieved successfully");
            resp.setData(rank);
            return ResponseEntity.ok(resp);
        } catch (Exception e) {
            BaseResponse resp = new BaseResponse();
            resp.setSuccess(false);
            resp.setMessage("Error retrieving team rank: " + e.getMessage());
            resp.setData(null);
            return ResponseEntity.status(500).body(resp);
        }
    }

    @GetMapping("/teams")
    public ResponseEntity<BaseResponse> listTeams() {
        try {
            List<Team> teams = teamRepository.findAll();
            Map<Long, Integer> judgePointsByTeamId = buildFinalJudgePointsByTeamId();
            List<Team> sortedTeams = sortTeamsByDisplayedPoints(teams, judgePointsByTeamId);
            // Build DTOs including member lists and rank
            List<TeamGetAllResponse> result = sortedTeams.stream().map((t) -> {
                List<TeamMemberResponse> members = teamMemberRepository.findByTeamId(t.getId());
                // rank will be filled later; set to 0 for now
                return new TeamGetAllResponse(t.getId(), t.getName(), t.getInviteCode(),
                        displayedTeamPoints(t, judgePointsByTeamId),
                        t.getGithubRepo(), t.getDevpostLink(), t.getLookingFor(), t.getRequestStatus(),
                        t.getProjectCategory(), 0, members);
            }).collect(Collectors.toList());
            // assign ranks based on order
            for (int i = 0; i < result.size(); i++) {
                result.get(i).setRank(i + 1);
            }
            BaseResponse resp = new BaseResponse();
            resp.setSuccess(true);
            resp.setMessage("Teams retrieved successfully");
            resp.setData(result);
            return ResponseEntity.ok(resp);
        } catch (Exception e) {
            BaseResponse resp = new BaseResponse();
            resp.setSuccess(false);
            resp.setMessage("Error retrieving teams: " + e.getMessage());
            resp.setData(Collections.emptyList());
            return ResponseEntity.status(500).body(resp);
        }
    }

    @GetMapping("/teams/{userId}")
    public ResponseEntity<BaseResponse> getTeamByUserId(@PathVariable("userId") Long userId) {
        try {
            // Find team by userId
            Team team = teamRepository.findByUserId(userId).orElse(null);
            if (team == null) {
                BaseResponse resp = new BaseResponse();
                resp.setSuccess(false);
                resp.setMessage("Team not found for the given userId");
                resp.setData(null);
                return ResponseEntity.badRequest().body(resp);
            }
            Map<Long, Integer> judgePointsByTeamId = buildFinalJudgePointsByTeamId();
            Team displayTeam = copyTeamForDisplay(team, judgePointsByTeamId, null);
            BaseResponse resp = new BaseResponse();
            resp.setSuccess(true);
            resp.setMessage("Team retrieved successfully");
            resp.setData(displayTeam);
            return ResponseEntity.ok(resp);
        } catch (Exception e) {
            BaseResponse resp = new BaseResponse();
            resp.setSuccess(false);
            resp.setMessage("Error retrieving team: " + e.getMessage());
            resp.setData(null);
            return ResponseEntity.status(500).body(resp);
        }
    }

    @GetMapping("/teams/top/points")
    public ResponseEntity<BaseResponse> getTopTeamByPoints() {
        try {
            Map<Long, Integer> judgePointsByTeamId = buildFinalJudgePointsByTeamId();
            List<Team> sortedTeams = sortTeamsByDisplayedPoints(teamRepository.findAll(), judgePointsByTeamId);
            Team topTeam = sortedTeams.isEmpty() ? null : sortedTeams.get(0);
            if (topTeam == null) {
                BaseResponse resp = new BaseResponse();
                resp.setSuccess(false);
                resp.setMessage("No teams found");
                resp.setData(null);
                return ResponseEntity.badRequest().body(resp);
            }
            BaseResponse resp = new BaseResponse();
            resp.setSuccess(true);
            resp.setMessage("Top team retrieved successfully");
            resp.setData(copyTeamForDisplay(topTeam, judgePointsByTeamId, 1));
            return ResponseEntity.ok(resp);
        } catch (Exception e) {
            BaseResponse resp = new BaseResponse();
            resp.setSuccess(false);
            resp.setMessage("Error retrieving top team: " + e.getMessage());
            resp.setData(null);
            return ResponseEntity.status(500).body(resp);
        }
    }

    @GetMapping("/teams/{teamId}/members")
    public ResponseEntity<BaseResponse> getTeamMembers(@PathVariable("teamId") Long teamId) {
        try {
            // Find team members by teamId
            List<TeamMemberResponse> members = teamMemberRepository.findByTeamId(teamId);
            BaseResponse resp = new BaseResponse();
            resp.setSuccess(true);
            resp.setMessage("Team members retrieved successfully");
            resp.setData(members);
            return ResponseEntity.ok(resp);
        } catch (Exception e) {
            BaseResponse resp = new BaseResponse();
            resp.setSuccess(false);
            resp.setMessage("Error retrieving team members: " + e.getMessage());
            resp.setData(Collections.emptyList());
            return ResponseEntity.status(500).body(resp);
        }
    }

    @GetMapping("/teams/{teamId}/points")
    public ResponseEntity<BaseResponse> getTeamPoints(@PathVariable("teamId") Long teamId) {
        try {
            // Calculate sum of points for team members
            int totalPoints = teamMemberRepository.sumOfPointsByTeamId(teamId);
            // Update team's total points
            Team team = teamRepository.findById(teamId).orElse(null);
            if (team != null) {
                team.setTotalPoints(totalPoints);
                teamRepository.save(team);
            }
            Map<Long, Integer> judgePointsByTeamId = buildFinalJudgePointsByTeamId();
            int displayedPoints = totalPoints + judgePointsByTeamId.getOrDefault(teamId, 0);
            BaseResponse resp = new BaseResponse();
            resp.setSuccess(true);
            resp.setMessage("Team points retrieved successfully");
            resp.setData(displayedPoints);
            return ResponseEntity.ok(resp);
        } catch (Exception e) {
            BaseResponse resp = new BaseResponse();
            resp.setSuccess(false);
            resp.setMessage("Error retrieving team points: " + e.getMessage());
            resp.setData(0);
            return ResponseEntity.status(500).body(resp);
        }
    }

    @PutMapping("/teams/{teamId}/check-in")
    @Transactional
    public ResponseEntity<BaseResponse> teamLeaderCheckInMembers(@PathVariable("teamId") Long teamId,
            @RequestBody Map<String, Object> req,
            HttpServletRequest request) {
        return updateTeamMembersCheckInStatus(teamId, req, true, request);
    }

    @PutMapping("/teams/{teamId}/check-out")
    @Transactional
    public ResponseEntity<BaseResponse> teamLeaderCheckOutMembers(@PathVariable("teamId") Long teamId,
            @RequestBody Map<String, Object> req,
            HttpServletRequest request) {
        return updateTeamMembersCheckInStatus(teamId, req, false, request);
    }

    private ResponseEntity<BaseResponse> updateTeamMembersCheckInStatus(Long teamId,
            Map<String, Object> req,
            boolean checkedIn,
            HttpServletRequest request) {
        try {
            HttpSession session = request.getSession(false);
            if (session == null || session.getAttribute("userId") == null) {
                return ResponseEntity.status(401).body(errorResponse("Unauthorized"));
            }

            Team team = teamRepository.findById(teamId).orElse(null);
            if (team == null) {
                return ResponseEntity.badRequest().body(errorResponse("Team not found"));
            }

            Long requesterUserId = (Long) session.getAttribute("userId");
            TeamMember requester = teamMemberRepository.findByUserId(requesterUserId);
            if (requester == null || requester.getTeam() == null || !teamId.equals(requester.getTeam().getId())) {
                return ResponseEntity.status(403).body(errorResponse("You are not a member of this team"));
            }
            if (!Boolean.TRUE.equals(requester.getIsCaptain()) && !Boolean.TRUE.equals(requester.getIsViceCaptain())) {
                return ResponseEntity.status(403)
                        .body(errorResponse("Only team leaders can update team check-in status"));
            }

            Object rawMemberIds = req == null ? null : req.get("memberIds");
            if (!(rawMemberIds instanceof List<?> rawIds) || rawIds.isEmpty()) {
                return ResponseEntity.badRequest().body(errorResponse("memberIds is required"));
            }

            List<Long> memberIds = new ArrayList<>();
            for (Object rawId : rawIds) {
                if (rawId == null) {
                    continue;
                }
                try {
                    memberIds.add(Long.valueOf(rawId.toString()));
                } catch (NumberFormatException ex) {
                    return ResponseEntity.badRequest().body(errorResponse("Invalid member id: " + rawId));
                }
            }

            if (memberIds.isEmpty()) {
                return ResponseEntity.badRequest().body(errorResponse("No valid memberIds provided"));
            }

            int updatedCount = 0;
            for (Long memberId : memberIds) {
                TeamMember member = teamMemberRepository.findByTeamIdAndUserId(teamId, memberId);
                if (member == null) {
                    return ResponseEntity.badRequest().body(errorResponse("User " + memberId + " is not on this team"));
                }
                Registration registration = registrationRepository.findById(memberId).orElse(null);
                if (registration == null) {
                    return ResponseEntity.badRequest().body(errorResponse("Participant " + memberId + " not found"));
                }
                registration.setCheckedIn(checkedIn);
                registrationRepository.save(registration);
                updatedCount++;
            }

            Map<String, Object> data = new HashMap<>();
            data.put("teamId", teamId);
            data.put("checkedIn", checkedIn);
            data.put("updatedCount", updatedCount);
            data.put("memberIds", memberIds);
            return ResponseEntity.ok(okResponse(
                    checkedIn ? "Selected team members checked in" : "Selected team members checked out", data));
        } catch (Exception e) {
            return ResponseEntity.status(500)
                    .body(errorResponse("Error updating team check-in status: " + e.getMessage()));
        }
    }

    // #region Team Inv & Req
    @GetMapping("/teams/invite/{inviteCode}")
    public ResponseEntity<BaseResponse> getTeamByInviteCode(@PathVariable("inviteCode") String inviteCode) {
        try {
            // Find team by invite code
            Team team = teamRepository.findByInviteCode(inviteCode).orElse(null);
            if (team == null) {
                BaseResponse resp = new BaseResponse();
                resp.setSuccess(false);
                resp.setMessage("Team not found for the given invite code");
                resp.setData(null);
                return ResponseEntity.badRequest().body(resp);
            }
            BaseResponse resp = new BaseResponse();
            resp.setSuccess(true);
            resp.setMessage("Team retrieved successfully");
            resp.setData(team);
            return ResponseEntity.ok(resp);
        } catch (Exception e) {
            BaseResponse resp = new BaseResponse();
            resp.setSuccess(false);
            resp.setMessage("Error retrieving team: " + e.getMessage());
            resp.setData(null);
            return ResponseEntity.status(500).body(resp);
        }
    }

    @PostMapping("/teams/invite/{inviteCode}/request")
    @Transactional
    public ResponseEntity<BaseResponse> createTeamInviteRequest(@PathVariable("inviteCode") String inviteCode,
            HttpServletRequest request) {
        try {
            // Verify session userId
            HttpSession httpSession = request.getSession(false);
            if (httpSession == null || httpSession.getAttribute("userId") == null) {
                BaseResponse resp = new BaseResponse();
                resp.setSuccess(false);
                resp.setMessage("Unauthorized to request team invite");
                resp.setData(null);
                return ResponseEntity.status(401).body(resp);
            }
            Long userId = (Long) httpSession.getAttribute("userId");
            TeamMember requestorMember = teamMemberRepository.findByUserId(userId);
            if (requestorMember != null && requestorMember.getTeam() != null) {
                BaseResponse resp = new BaseResponse();
                resp.setSuccess(false);
                resp.setMessage("Leave your current team before requesting to join another team");
                resp.setData(null);
                return ResponseEntity.badRequest().body(resp);
            }
            // Find team by ID
            Team team = teamRepository.findByInviteCode(inviteCode).orElse(null);
            if (team == null) {
                BaseResponse resp = new BaseResponse();
                resp.setSuccess(false);
                resp.setMessage("Team not found");
                resp.setData(null);
                return ResponseEntity.badRequest().body(resp);
            }
            if (!"open".equals(team.getRequestStatus())) {
                BaseResponse resp = new BaseResponse();
                resp.setSuccess(false);
                resp.setMessage("Team is not accepting requests at this time");
                resp.setData(null);
                return ResponseEntity.badRequest().body(resp);
            }
            // Get team captain email
            TeamMember captain = teamMemberRepository.findByTeamIdAndIsCaptainTrue(team.getId());
            if (captain == null) {
                BaseResponse resp = new BaseResponse();
                resp.setSuccess(false);
                resp.setMessage("Team captain not found");
                resp.setData(null);
                return ResponseEntity.badRequest().body(resp);
            }
            Registration captainUser = registrationRepository.findById(captain.getUserId()).orElse(null);
            if (captainUser == null) {
                BaseResponse resp = new BaseResponse();
                resp.setSuccess(false);
                resp.setMessage("Team captain not found");
                resp.setData(null);
                return ResponseEntity.badRequest().body(resp);
            }
            // Create team invite request
            teamRequestRepository.deleteByUserIdAndTeamId(userId, team.getId());
            TeamRequest teamRequest = new TeamRequest();
            teamRequest.setUserId(userId);
            teamRequest.setTeamId(team.getId());
            teamRequest.setExpiryTimestamp(new Timestamp(System.currentTimeMillis() + 48 * 60 * 60 * 1000)); // 48 hours
            teamRequest.setStatus(TeamRequestStatus.PENDING);
            teamRequestRepository.save(teamRequest);
            // Send request email to captain
            String emailBody = "A user has requested to join your team '" + team.getName() + "'.\n\n"
                    + "To approve or reject this request, please log in to your account and navigate to the team section.\n\n"
                    + "Thank you,\n"
                    + "eHacks Team";
            emailService.sendEmail(captainUser.getEmail(), "siue.ehacks@gmail.com", emailBody,
                    "eHacks No Reply", "Team Join Request");
            BaseResponse resp = new BaseResponse();
            resp.setSuccess(true);
            resp.setMessage("Team invite request created and email sent");
            resp.setData(null);
            return ResponseEntity.ok(resp);
        } catch (Exception e) {
            BaseResponse resp = new BaseResponse();
            resp.setSuccess(false);
            resp.setMessage("Error creating team invite request: " + e.getMessage());
            resp.setData(null);
            return ResponseEntity.status(500).body(resp);
        }
    }

    @GetMapping("/teams/{teamId}/requests")
    public ResponseEntity<BaseResponse> getTeamRequests(@PathVariable("teamId") Long teamId) {
        try {
            // Find team requests by teamId
            List<TeamJoinRequestsResponse> request = teamRequestRepository.findByTeamIdAndStatus(teamId,
                    TeamRequestStatus.PENDING);
            BaseResponse resp = new BaseResponse();
            resp.setSuccess(true);
            resp.setMessage("Team requests retrieved successfully");
            resp.setData(request);
            return ResponseEntity.ok(resp);
        } catch (Exception e) {
            BaseResponse resp = new BaseResponse();
            resp.setSuccess(false);
            resp.setMessage("Error retrieving team requests: " + e.getMessage());
            resp.setData(null);
            return ResponseEntity.status(500).body(resp);
        }
    }

    @PostMapping("/teams/{teamId}/requests/{userId}/approve")
    @Transactional
    public ResponseEntity<BaseResponse> approveTeamInviteRequest(@PathVariable("teamId") Long teamId,
            @PathVariable("userId") String userId,
            HttpServletRequest request) {
        try {
            // Find team request by ID
            TeamRequest teamRequest = teamRequestRepository.findByUserIdAndTeamIdAndStatus(Long.valueOf(userId), teamId,
                    TeamRequestStatus.PENDING);
            if (teamRequest == null || !teamRequest.getTeamId().equals(teamId)
                    || teamRequest.getExpiryTimestamp().before(new Timestamp(System.currentTimeMillis()))) {
                BaseResponse resp = new BaseResponse();
                resp.setSuccess(false);
                resp.setMessage("Invalid or expired team request");
                resp.setData(null);
                return ResponseEntity.badRequest().body(resp);
            }
            // verify team member authority
            HttpSession httpSession = request.getSession(false);
            if (httpSession == null || httpSession.getAttribute("userId") == null) {
                BaseResponse resp = new BaseResponse();
                resp.setSuccess(false);
                resp.setMessage("Unauthorized to approve team invite");
                resp.setData(null);
                return ResponseEntity.status(401).body(resp);
            }
            TeamMember approverMember = teamMemberRepository
                    .findByTeamIdAndUserId(teamId, (Long) httpSession.getAttribute("userId"));
            if (approverMember == null || (!approverMember.getIsCaptain() && !approverMember.getIsViceCaptain())) {
                BaseResponse resp = new BaseResponse();
                resp.setSuccess(false);
                resp.setMessage("Insufficient permissions to approve team invite");
                resp.setData(null);
                return ResponseEntity.status(403).body(resp);
            }
            // Add user to team
            TeamMember newMember = teamMemberRepository.findByUserId(teamRequest.getUserId());
            if (newMember == null) {
                newMember = new TeamMember();
                newMember.setUserId(teamRequest.getUserId());
            } else if (newMember.getTeam() != null && !newMember.getTeam().getId().equals(teamId)) {
                BaseResponse resp = new BaseResponse();
                resp.setSuccess(false);
                resp.setMessage("User must leave their current team before joining another team");
                resp.setData(null);
                return ResponseEntity.badRequest().body(resp);
            }
            Team team = teamRepository.findById(teamId).orElse(null);
            newMember.setTeam(team);
            teamMemberRepository.save(newMember);
            // Update request status
            teamRequest.setStatus(TeamRequestStatus.ACCEPTED);
            teamRequestRepository.save(teamRequest);

            // Once a user is on a team, remove any other pending team requests.
            teamRequestRepository.deleteByUserIdAndStatus(teamRequest.getUserId(), TeamRequestStatus.PENDING);
            BaseResponse resp = new BaseResponse();
            resp.setSuccess(true);
            resp.setMessage("Team invite request approved successfully");
            resp.setData(null);
            return ResponseEntity.ok(resp);
        } catch (NumberFormatException e) {
            BaseResponse resp = new BaseResponse();
            resp.setSuccess(false);
            resp.setMessage("Error approving team invite request: " + e.getMessage());
            resp.setData(null);
            return ResponseEntity.status(500).body(resp);
        }
    }

    @PostMapping("/teams/{teamId}/requests/{userId}/reject")
    @Transactional
    public ResponseEntity<BaseResponse> rejectTeamInviteRequest(@PathVariable("teamId") Long teamId,
            @PathVariable("userId") String userId,
            HttpServletRequest request) {
        try {
            // Find team request by ID
            TeamRequest teamRequest = teamRequestRepository.findByUserIdAndTeamId(Long.valueOf(userId), teamId);
            if (teamRequest == null || !teamRequest.getTeamId().equals(teamId)
                    || teamRequest.getExpiryTimestamp().before(new Timestamp(System.currentTimeMillis()))) {
                BaseResponse resp = new BaseResponse();
                resp.setSuccess(false);
                resp.setMessage("Invalid or expired team request");
                resp.setData(null);
                return ResponseEntity.badRequest().body(resp);
            }
            // Update request status
            teamRequest.setStatus(TeamRequestStatus.REJECTED);
            teamRequestRepository.save(teamRequest);
            BaseResponse resp = new BaseResponse();
            resp.setSuccess(true);
            resp.setMessage("Team invite request rejected successfully");
            resp.setData(null);
            return ResponseEntity.ok(resp);
        } catch (NumberFormatException e) {
            BaseResponse resp = new BaseResponse();
            resp.setSuccess(false);
            resp.setMessage("Error rejecting team invite request: " + e.getMessage());
            resp.setData(null);
            return ResponseEntity.status(500).body(resp);
        }
    }

    @GetMapping("/joinTeam/{inviteCode}")
    public ResponseEntity<BaseResponse> createInviteRequest(@PathVariable("inviteCode") String inviteCode,
            HttpServletRequest request) {
        try {
            // Find team by invite code
            Team team = teamRepository.findByInviteCode(inviteCode).orElse(null);
            if (team == null) {
                BaseResponse resp = new BaseResponse();
                resp.setSuccess(false);
                resp.setMessage("Invalid invite code");
                resp.setData(null);
                return ResponseEntity.badRequest().body(resp);
            }
            // Create team request
            HttpSession httpSession = request.getSession(false);
            if (httpSession == null || httpSession.getAttribute("userId") == null) {
                BaseResponse resp = new BaseResponse();
                resp.setSuccess(false);
                resp.setMessage("Unauthorized to join team");
                resp.setData(null);
                return ResponseEntity.status(401).body(resp);
            }
            Long userId = (Long) httpSession.getAttribute("userId");
            TeamMember requestorMember = teamMemberRepository.findByUserId(userId);
            if (requestorMember != null && requestorMember.getTeam() != null) {
                BaseResponse resp = new BaseResponse();
                resp.setSuccess(false);
                resp.setMessage("Leave your current team before requesting to join another team");
                resp.setData(null);
                return ResponseEntity.badRequest().body(resp);
            }
            // Check for existing pending request
            TeamRequest existingRequest = teamRequestRepository.findByUserIdAndTeamId(userId, team.getId());
            if (existingRequest != null && existingRequest.getStatus().equals(TeamRequestStatus.PENDING)) {
                BaseResponse resp = new BaseResponse();
                resp.setSuccess(false);
                resp.setMessage("Existing pending team request found");
                resp.setData(null);
                return ResponseEntity.badRequest().body(resp);
            }
            if (existingRequest != null && existingRequest.getStatus().equals(TeamRequestStatus.REJECTED)) {
                BaseResponse resp = new BaseResponse();
                resp.setSuccess(false);
                resp.setMessage("Your previous request was rejected. Please contact an admin for further assistance.");
                resp.setData(null);
                return ResponseEntity.badRequest().body(resp);
            }
            teamRequestRepository.deleteByUserIdAndTeamId(userId, team.getId());
            TeamRequest teamRequest = new TeamRequest();
            teamRequest.setUserId(userId);
            teamRequest.setTeamId(team.getId());
            teamRequest.setExpiryTimestamp(new Timestamp(System.currentTimeMillis() + 48 * 60 * 60 * 1000)); // 48 hours
            teamRequest.setStatus(TeamRequestStatus.PENDING);
            teamRequestRepository.save(teamRequest);
            BaseResponse resp = new BaseResponse();
            resp.setSuccess(true);
            resp.setMessage("Joined team successfully");
            resp.setData(team);
            return ResponseEntity.ok(resp);
        } catch (Exception e) {
            BaseResponse resp = new BaseResponse();
            resp.setSuccess(false);
            resp.setMessage("Error joining team: " + e.getMessage());
            resp.setData(null);
            return ResponseEntity.status(500).body(resp);
        }
    }

    // #endregion Team Inv & Req
    @PostMapping("/teams")
    @Transactional
    public ResponseEntity<BaseResponse> createTeam(@RequestBody TeamCreateRequest req,
            HttpServletRequest request) {
        HttpSession httpSession = request.getSession(false);
        Long creatorUserId = (httpSession != null && httpSession.getAttribute("userId") != null)
                ? (Long) httpSession.getAttribute("userId")
                : null;
        if (creatorUserId == null) {
            BaseResponse resp = new BaseResponse();
            resp.setSuccess(false);
            resp.setMessage("User is not logged in");
            resp.setData(null);
            return ResponseEntity.status(401).body(resp);
        }

        TeamMember creatorMember = teamMemberRepository.findByUserId(creatorUserId);
        if (creatorMember == null) {
            BaseResponse resp = new BaseResponse();
            resp.setSuccess(false);
            resp.setMessage("Team member profile not found for user");
            resp.setData(null);
            return ResponseEntity.badRequest().body(resp);
        }

        if (creatorMember.getTeam() != null) {
            BaseResponse resp = new BaseResponse();
            resp.setSuccess(false);
            resp.setMessage("Leave your current team before creating a new one");
            resp.setData(creatorMember.getTeam());
            return ResponseEntity.badRequest().body(resp);
        }

        // Verify req data
        if (req.getName() == null || req.getName().trim().isEmpty()
                || req.getGithubRepo() == null || req.getGithubRepo().trim().isEmpty() ||
                req.getDevpostLink() == null || req.getDevpostLink().trim().isEmpty() ||
                req.getLookingFor() == null || req.getLookingFor().trim().isEmpty() ||
                req.getRequestStatus() == null || req.getRequestStatus().trim().isEmpty()) {
            BaseResponse resp = new BaseResponse();
            resp.setSuccess(false);
            resp.setMessage("Invalid team data");
            resp.setData(req);
            return ResponseEntity.badRequest().body(resp);
        }

        Team newTeam = new Team();
        newTeam.setName(req.getName());
        newTeam.setGithubRepo(req.getGithubRepo());
        newTeam.setDevpostLink(req.getDevpostLink());
        newTeam.setTotalPoints(0);
        newTeam.setLookingFor(req.getLookingFor());
        newTeam.setRequestStatus(req.getRequestStatus());
        newTeam.generateInviteCode();
        teamRepository.save(newTeam);

        // Add creator as team member after lock/validation.
        creatorMember.setTeam(newTeam);
        creatorMember.setIsCaptain(true);
        creatorMember.setIsViceCaptain(false);
        teamMemberRepository.save(creatorMember);

        // Team creators should not keep pending requests to other teams.
        teamRequestRepository.deleteByUserIdAndStatus(creatorUserId, TeamRequestStatus.PENDING);

        BaseResponse resp = new BaseResponse();
        resp.setSuccess(true);
        resp.setMessage("Team created successfully");
        resp.setData(newTeam);
        return ResponseEntity.ok(resp);
    }

    @PutMapping("/teams/{teamId}")
    @Transactional
    public ResponseEntity<BaseResponse> updateTeam(@PathVariable("teamId") Long teamId,
            @RequestBody TeamUpdateRequest req,
            HttpServletRequest request) {
        try {
            // Verify req data
            if (req.getName() == null || req.getName().trim().isEmpty()
                    || req.getGithubRepo() == null || req.getGithubRepo().trim().isEmpty() ||
                    req.getDevpostLink() == null || req.getDevpostLink().trim().isEmpty() ||
                    req.getLookingFor() == null || req.getLookingFor().trim().isEmpty() ||
                    req.getRequestStatus() == null || req.getRequestStatus().trim().isEmpty()) {
                BaseResponse resp = new BaseResponse();
                resp.setSuccess(false);
                resp.setMessage("Invalid team data");
                resp.setData(req);
                return ResponseEntity.badRequest().body(resp);
            }
            // Find existing team
            Team existingTeam = teamRepository.findById(teamId).orElse(null);
            if (existingTeam == null) {
                BaseResponse resp = new BaseResponse();
                resp.setSuccess(false);
                resp.setMessage("Team not found");
                resp.setData(null);
                return ResponseEntity.badRequest().body(resp);
            }
            existingTeam.setName(req.getName());
            existingTeam.setGithubRepo(req.getGithubRepo());
            existingTeam.setDevpostLink(req.getDevpostLink());
            existingTeam.setLookingFor(req.getLookingFor());
            existingTeam.setRequestStatus(req.getRequestStatus());
            teamRepository.save(existingTeam);
            BaseResponse resp = new BaseResponse();
            resp.setSuccess(true);
            resp.setMessage("Team updated successfully");
            resp.setData(existingTeam);
            return ResponseEntity.ok(resp);
        } catch (Exception e) {
            BaseResponse resp = new BaseResponse();
            resp.setSuccess(false);
            resp.setMessage("Error updating team: " + e.getMessage());
            resp.setData(null);
            return ResponseEntity.status(500).body(resp);
        }
    }

    @GetMapping("/teams/{teamId}/members/{userId}/promote")
    @Transactional
    public ResponseEntity<BaseResponse> promoteTeamMember(@PathVariable("teamId") Long teamId,
            @PathVariable("userId") Long userId,
            HttpServletRequest request) {
        try {
            // verify session user is captain
            HttpSession httpSession = request.getSession(false);
            if (httpSession == null || httpSession.getAttribute("userId") == null) {
                BaseResponse resp = new BaseResponse();
                resp.setSuccess(false);
                resp.setMessage("Unauthorized to promote team member");
                resp.setData(null);
                return ResponseEntity.status(401).body(resp);
            }
            Long sessionUserId = (Long) httpSession.getAttribute("userId");
            TeamMember sessionMember = teamMemberRepository.findByTeamIdAndUserId(teamId, sessionUserId);
            if (sessionMember == null || !sessionMember.getIsCaptain()) {
                BaseResponse resp = new BaseResponse();
                resp.setSuccess(false);
                resp.setMessage("Only team captains can promote members");
                resp.setData(null);
                return ResponseEntity.status(403).body(resp);
            }
            // Find team member by userId and teamId
            TeamMember member = teamMemberRepository.findByTeamIdAndUserId(teamId, userId);
            if (member == null) {
                BaseResponse resp = new BaseResponse();
                resp.setSuccess(false);
                resp.setMessage("Team member not found");
                resp.setData(null);
                return ResponseEntity.badRequest().body(resp);
            }
            // Promote to next rank
            if (!member.getIsViceCaptain() && !member.getIsCaptain()) {
                // Promote to vice captain
                TeamMember currentViceCaptain = teamMemberRepository.findByTeamIdAndIsViceCaptainTrue(teamId);
                if (currentViceCaptain != null) {
                    currentViceCaptain.setIsViceCaptain(false);
                    teamMemberRepository.save(currentViceCaptain);
                }
                member.setIsViceCaptain(true);
                teamMemberRepository.save(member);
                BaseResponse resp = new BaseResponse();
                resp.setSuccess(true);
                resp.setMessage("Team member promoted to vice captain successfully");
                resp.setData(null);
                return ResponseEntity.ok(resp);
            } else if (member.getIsViceCaptain() && !member.getIsCaptain()) {
                // Promote to captain
                TeamMember currentCaptain = teamMemberRepository.findByTeamIdAndIsCaptainTrue(teamId);
                if (currentCaptain != null) {
                    currentCaptain.setIsCaptain(false);
                    teamMemberRepository.save(currentCaptain);
                }
                member.setIsCaptain(true);
                member.setIsViceCaptain(false);
                teamMemberRepository.save(member);
                BaseResponse resp = new BaseResponse();
                resp.setSuccess(true);
                resp.setMessage("Team member promoted to captain successfully");
                resp.setData(null);
                return ResponseEntity.ok(resp);
            } else {
                member.setIsCaptain(false);
                member.setIsViceCaptain(false);
                BaseResponse resp = new BaseResponse();
                resp.setSuccess(false);
                resp.setMessage("Team member authority was reset due to inconsistency, try reassigning roles.");
                resp.setData(null);
                return ResponseEntity.badRequest().body(resp);
            }
        } catch (Exception e) {
            BaseResponse resp = new BaseResponse();
            resp.setSuccess(false);
            resp.setMessage("Error promoting team member: " + e.getMessage());
            resp.setData(null);
            return ResponseEntity.status(500).body(resp);
        }
    }

    @GetMapping("/teams/{teamId}/members/{userId}/demote")
    @Transactional
    public ResponseEntity<BaseResponse> demoteTeamMember(@PathVariable("teamId") Long teamId,
            @PathVariable("userId") Long userId,
            HttpServletRequest request) {
        try {
            // verify session user is captain
            HttpSession httpSession = request.getSession(false);
            if (httpSession == null || httpSession.getAttribute("userId") == null) {
                BaseResponse resp = new BaseResponse();
                resp.setSuccess(false);
                resp.setMessage("Unauthorized to demote team member");
                resp.setData(null);
                return ResponseEntity.status(401).body(resp);
            }
            Long sessionUserId = (Long) httpSession.getAttribute("userId");
            TeamMember sessionMember = teamMemberRepository.findByTeamIdAndUserId(teamId, sessionUserId);
            if (sessionMember == null || !sessionMember.getIsCaptain()) {
                BaseResponse resp = new BaseResponse();
                resp.setSuccess(false);
                resp.setMessage("Only team captains can demote members");
                resp.setData(null);
                return ResponseEntity.status(403).body(resp);
            }
            // Find team member by userId and teamId
            TeamMember member = teamMemberRepository.findByTeamIdAndUserId(teamId, userId);
            if (member == null) {
                BaseResponse resp = new BaseResponse();
                resp.setSuccess(false);
                resp.setMessage("Team member not found");
                resp.setData(null);
                return ResponseEntity.badRequest().body(resp);
            }
            // Demote member
            member.setIsCaptain(false);
            member.setIsViceCaptain(false);
            teamMemberRepository.save(member);
            BaseResponse resp = new BaseResponse();
            resp.setSuccess(true);
            resp.setMessage("Team member demoted successfully");
            resp.setData(null);
            return ResponseEntity.ok(resp);
        } catch (Exception e) {
            BaseResponse resp = new BaseResponse();
            resp.setSuccess(false);
            resp.setMessage("Error demoting team member: " + e.getMessage());
            resp.setData(null);
            return ResponseEntity.status(500).body(resp);
        }
    }

    @GetMapping("/teams/{teamId}/members/{userId}/kick")
    @Transactional
    public ResponseEntity<BaseResponse> kickTeamMember(@PathVariable("teamId") Long teamId,
            @PathVariable("userId") Long userId,
            HttpServletRequest request) {
        try {
            // verify session user is captain or vice captain
            HttpSession httpSession = request.getSession(false);
            if (httpSession == null || httpSession.getAttribute("userId") == null) {
                BaseResponse resp = new BaseResponse();
                resp.setSuccess(false);
                resp.setMessage("Unauthorized to kick team member");
                resp.setData(null);
                return ResponseEntity.status(401).body(resp);
            }
            Long sessionUserId = (Long) httpSession.getAttribute("userId");
            TeamMember sessionMember = teamMemberRepository.findByTeamIdAndUserId(teamId, sessionUserId);
            if (sessionMember == null || (!sessionMember.getIsCaptain() && !sessionMember.getIsViceCaptain())) {
                BaseResponse resp = new BaseResponse();
                resp.setSuccess(false);
                resp.setMessage("Only team captains or vice captains can kick members");
                resp.setData(null);
                return ResponseEntity.status(403).body(resp);
            }
            // Find team member by userId and teamId
            TeamMember member = teamMemberRepository.findByTeamIdAndUserId(teamId, userId);
            if (member == null) {
                BaseResponse resp = new BaseResponse();
                resp.setSuccess(false);
                resp.setMessage("Team member not found");
                resp.setData(null);
                return ResponseEntity.badRequest().body(resp);
            }
            // Kick member
            member.setTeam(null);
            member.setIsCaptain(false);
            member.setIsViceCaptain(false);
            teamMemberRepository.save(member);
            BaseResponse resp = new BaseResponse();
            resp.setSuccess(true);
            resp.setMessage("Team member kicked successfully");
            resp.setData(null);
            return ResponseEntity.ok(resp);
        } catch (Exception e) {
            BaseResponse resp = new BaseResponse();
            resp.setSuccess(false);
            resp.setMessage("Error kicking team member: " + e.getMessage());
            resp.setData(null);
            return ResponseEntity.status(500).body(resp);
        }
    }

    @PostMapping("/teams/{teamId}/leave")
    @Transactional
    public ResponseEntity<BaseResponse> leaveTeam(@PathVariable("teamId") Long teamId,
            HttpServletRequest request) {
        try {
            HttpSession httpSession = request.getSession(false);
            if (httpSession == null || httpSession.getAttribute("userId") == null) {
                BaseResponse resp = new BaseResponse();
                resp.setSuccess(false);
                resp.setMessage("Unauthorized to leave team");
                resp.setData(null);
                return ResponseEntity.status(401).body(resp);
            }

            Long sessionUserId = (Long) httpSession.getAttribute("userId");
            TeamMember leavingMember = teamMemberRepository.findByUserId(sessionUserId);

            if (leavingMember == null || leavingMember.getTeam() == null
                    || !teamId.equals(leavingMember.getTeam().getId())) {
                BaseResponse resp = new BaseResponse();
                resp.setSuccess(false);
                resp.setMessage("You are not a member of this team");
                resp.setData(null);
                return ResponseEntity.badRequest().body(resp);
            }

            Team currentTeam = leavingMember.getTeam();
            boolean wasCaptain = Boolean.TRUE.equals(leavingMember.getIsCaptain());

            leavingMember.setTeam(null);
            leavingMember.setIsCaptain(false);
            leavingMember.setIsViceCaptain(false);
            teamMemberRepository.save(leavingMember);

            List<TeamMember> remainingMembers = teamMemberRepository.findAllEntitiesByTeamId(teamId);

            if (remainingMembers.isEmpty()) {
                teamRepository.delete(currentTeam);

                BaseResponse resp = new BaseResponse();
                resp.setSuccess(true);
                resp.setMessage("Left team successfully. Team was deleted because no members remained.");
                resp.setData(null);
                return ResponseEntity.ok(resp);
            }

            if (wasCaptain) {
                TeamMember nextCaptain = pickNextCaptain(remainingMembers);
                for (TeamMember member : remainingMembers) {
                    member.setIsCaptain(false);
                }

                if (nextCaptain != null) {
                    nextCaptain.setIsCaptain(true);
                    nextCaptain.setIsViceCaptain(false);
                }

                teamMemberRepository.saveAll(remainingMembers);

                BaseResponse resp = new BaseResponse();
                resp.setSuccess(true);
                resp.setMessage("Left team successfully. Leadership was reassigned.");
                resp.setData(null);
                return ResponseEntity.ok(resp);
            }

            BaseResponse resp = new BaseResponse();
            resp.setSuccess(true);
            resp.setMessage("Left team successfully");
            resp.setData(null);
            return ResponseEntity.ok(resp);
        } catch (Exception e) {
            BaseResponse resp = new BaseResponse();
            resp.setSuccess(false);
            resp.setMessage("Error leaving team: " + e.getMessage());
            resp.setData(null);
            return ResponseEntity.status(500).body(resp);
        }
    }

    @PutMapping("/admins/teams/{teamId}/category")
    @Transactional
    public ResponseEntity<BaseResponse> setTeamProjectCategory(@PathVariable("teamId") Long teamId,
            @RequestBody TeamCategoryUpdateRequest req,
            HttpServletRequest request) {
        try {
            Admin currentAdmin = getCurrentAdminFromSession(request);
            if (currentAdmin == null) {
                return ResponseEntity.status(401).body(errorResponse("Unauthorized"));
            }
            if (!canAssignJudges(currentAdmin) && !canEditJudges(currentAdmin)) {
                return ResponseEntity.status(403).body(errorResponse("Insufficient permissions to set team category"));
            }

            Team team = teamRepository.findById(teamId).orElse(null);
            if (team == null) {
                return ResponseEntity.badRequest().body(errorResponse("Team not found"));
            }

            String rawCategory = req == null ? null : req.getProjectCategory();
            String normalizedCategory = normalizeProjectCategory(rawCategory);

            // Explicitly allow clearing category via blank/null/"not set" values from admin
            // UI.
            if (rawCategory != null) {
                String trimmed = rawCategory.trim();
                if (trimmed.equalsIgnoreCase("not set") || trimmed.equalsIgnoreCase("unset")
                        || trimmed.equalsIgnoreCase("none")) {
                    normalizedCategory = null;
                }
            }

            if (normalizedCategory == null && rawCategory != null && !rawCategory.trim().isEmpty()) {
                String trimmed = rawCategory.trim();
                boolean isClearToken = trimmed.equalsIgnoreCase("not set")
                        || trimmed.equalsIgnoreCase("unset")
                        || trimmed.equalsIgnoreCase("none");
                if (!isClearToken) {
                    return ResponseEntity.badRequest().body(errorResponse("Invalid project category"));
                }
            }

            team.setProjectCategory(normalizedCategory);
            teamRepository.save(team);

            Map<String, Object> data = new HashMap<>();
            data.put("teamId", team.getId());
            data.put("projectCategory", team.getProjectCategory());
            data.put("projectCategoryDisplay", toDisplayCategory(team.getProjectCategory()));
            return ResponseEntity.ok(okResponse("Team category updated successfully", data));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(errorResponse("Error setting team category: " + e.getMessage()));
        }
    }

    // #endregion Team
    // #region Judge
    @GetMapping("/admins/judges")
    public ResponseEntity<BaseResponse> getJudges(HttpServletRequest request) {
        try {
            Admin currentAdmin = getCurrentAdminFromSession(request);
            if (currentAdmin == null) {
                return ResponseEntity.status(401).body(errorResponse("Unauthorized"));
            }
            if (!canViewJudges(currentAdmin)) {
                return ResponseEntity.status(403).body(errorResponse("Insufficient permissions to view judges"));
            }

            List<Map<String, Object>> judges = judgeRepository.findAllByOrderByCreatedAtDesc().stream().map(judge -> {
                Map<String, Object> row = new HashMap<>();
                row.put("id", judge.getId());
                row.put("name", judge.getName());
                row.put("email", judge.getEmail());
                row.put("loginCode", judge.getLoginCode());
                row.put("isActive", judge.getIsActive());
                row.put("createdAt", judge.getCreatedAt());
                row.put("updatedAt", judge.getUpdatedAt());
                return row;
            }).collect(Collectors.toList());

            return ResponseEntity.ok(okResponse("Judges retrieved successfully", judges));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(errorResponse("Error retrieving judges: " + e.getMessage()));
        }
    }

    @PostMapping("/admins/judges")
    @Transactional
    public ResponseEntity<BaseResponse> createJudge(@RequestBody JudgeCreateRequest req,
            HttpServletRequest request) {
        try {
            Admin currentAdmin = getCurrentAdminFromSession(request);
            if (currentAdmin == null) {
                return ResponseEntity.status(401).body(errorResponse("Unauthorized"));
            }
            if (!canCreateJudges(currentAdmin)) {
                return ResponseEntity.status(403).body(errorResponse("Insufficient permissions to create judges"));
            }

            String name = req.getName() == null ? "" : req.getName().trim();
            String email = req.getEmail() == null ? "" : req.getEmail().trim().toLowerCase();
            if (name.isEmpty() || email.isEmpty() || !email.contains("@") || !email.contains(".")) {
                return ResponseEntity.badRequest().body(errorResponse("Valid judge name and email are required"));
            }
            if (judgeRepository.existsByEmailIgnoreCase(email)) {
                return ResponseEntity.badRequest().body(errorResponse("A judge with this email already exists"));
            }

            String judgeCode = generateJudgeCode();
            Timestamp now = new Timestamp(System.currentTimeMillis());

            Judge judge = new Judge();
            judge.setName(name);
            judge.setEmail(email);
            judge.setLoginCode(judgeCode);
            judge.setIsActive(true);
            judge.setCreatedAt(now);
            judge.setUpdatedAt(now);
            judgeRepository.save(judge);

            String host = "ehacks.cs.siue.edu";
            String scheme = request.getHeader("X-Forwarded-Proto");
            if (scheme == null || scheme.isBlank()) {
                scheme = request.getScheme();
            }
            String judgePortalLink = scheme + "://" + host + "/judge/login";

            boolean emailSent = true;
            String emailWarning = null;
            try {
                String body = "Hello " + judge.getName() + ",\n\n"
                        + "You have been registered as a judge for eHacks.\n\n"
                        + "Judge Portal: " + judgePortalLink + "\n"
                        + "Judge Login Code: " + judgeCode + "\n\n"
                        + "Use this code to log in and complete judging forms.\n\n"
                        + "Thanks,\n"
                        + "eHacks Team";
                emailService.sendEmail(judge.getEmail(), "siue.ehacks@gmail.com", body, "eHacks No Reply",
                        "Your eHacks Judge Login Code");
            } catch (Exception emailEx) {
                emailSent = false;
                emailWarning = emailEx.getMessage();
            }

            Map<String, Object> data = new HashMap<>();
            data.put("id", judge.getId());
            data.put("name", judge.getName());
            data.put("email", judge.getEmail());
            data.put("loginCode", judge.getLoginCode());
            data.put("isActive", judge.getIsActive());
            data.put("emailSent", emailSent);
            data.put("judgePortalLink", judgePortalLink);
            if (!emailSent) {
                data.put("emailWarning", emailWarning);
                return ResponseEntity.ok(okResponse("Judge created, but email failed to send", data));
            }

            return ResponseEntity.ok(okResponse("Judge created successfully", data));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(errorResponse("Error creating judge: " + e.getMessage()));
        }
    }

    @PutMapping("/admins/judges/{judgeId}")
    @Transactional
    public ResponseEntity<BaseResponse> updateJudge(@PathVariable("judgeId") Long judgeId,
            @RequestBody Map<String, Object> req,
            HttpServletRequest request) {
        try {
            Admin currentAdmin = getCurrentAdminFromSession(request);
            if (currentAdmin == null) {
                return ResponseEntity.status(401).body(errorResponse("Unauthorized"));
            }
            if (!canEditJudges(currentAdmin)) {
                return ResponseEntity.status(403).body(errorResponse("Insufficient permissions to update judges"));
            }

            Judge judge = judgeRepository.findById(judgeId).orElse(null);
            if (judge == null) {
                return ResponseEntity.badRequest().body(errorResponse("Judge not found"));
            }

            Object nameObj = req.get("name");
            if (nameObj instanceof String && !((String) nameObj).trim().isEmpty()) {
                judge.setName(((String) nameObj).trim());
            }

            Object emailObj = req.get("email");
            if (emailObj instanceof String && !((String) emailObj).trim().isEmpty()) {
                String email = ((String) emailObj).trim().toLowerCase();
                if (!email.equalsIgnoreCase(judge.getEmail()) && judgeRepository.existsByEmailIgnoreCase(email)) {
                    return ResponseEntity.badRequest().body(errorResponse("A judge with this email already exists"));
                }
                judge.setEmail(email);
            }

            Object activeObj = req.get("isActive");
            if (activeObj instanceof Boolean isActive) {
                judge.setIsActive(isActive);
            }

            judge.setUpdatedAt(new Timestamp(System.currentTimeMillis()));
            judgeRepository.save(judge);

            return ResponseEntity.ok(okResponse("Judge updated successfully", judge));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(errorResponse("Error updating judge: " + e.getMessage()));
        }
    }

    @PostMapping("/admins/judges/{judgeId}/resend-code")
    public ResponseEntity<BaseResponse> resendJudgeCode(@PathVariable("judgeId") Long judgeId,
            HttpServletRequest request) {
        try {
            Admin currentAdmin = getCurrentAdminFromSession(request);
            if (currentAdmin == null) {
                return ResponseEntity.status(401).body(errorResponse("Unauthorized"));
            }
            if (!canEditJudges(currentAdmin)) {
                return ResponseEntity.status(403).body(errorResponse("Insufficient permissions to resend judge code"));
            }

            Judge judge = judgeRepository.findById(judgeId).orElse(null);
            if (judge == null) {
                return ResponseEntity.badRequest().body(errorResponse("Judge not found"));
            }

            String host = "ehacks.cs.siue.edu";
            String scheme = request.getHeader("X-Forwarded-Proto");
            if (scheme == null || scheme.isBlank()) {
                scheme = request.getScheme();
            }
            String judgePortalLink = scheme + "://" + host + "/judge/login";

            String body = "Hello " + judge.getName() + ",\n\n"
                    + "Here is your judge login information:\n\n"
                    + "Judge Portal: " + judgePortalLink + "\n"
                    + "Judge Login Code: " + judge.getLoginCode() + "\n\n"
                    + "Thanks,\n"
                    + "eHacks Team";

            emailService.sendEmail(judge.getEmail(), "siue.ehacks@gmail.com", body, "eHacks No Reply",
                    "Your eHacks Judge Login Code");

            return ResponseEntity.ok(okResponse("Judge code email sent successfully", null));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(errorResponse("Error resending judge code: " + e.getMessage()));
        }
    }

    @GetMapping("/admins/judge-questions")
    public ResponseEntity<BaseResponse> getAdminJudgeQuestions(HttpServletRequest request) {
        try {
            Admin currentAdmin = getCurrentAdminFromSession(request);
            if (currentAdmin == null) {
                return ResponseEntity.status(401).body(errorResponse("Unauthorized"));
            }
            if (!canViewJudges(currentAdmin)) {
                return ResponseEntity.status(403)
                        .body(errorResponse("Insufficient permissions to view judge questions"));
            }

            ensureJudgeQuestionsSeeded();
            List<Map<String, Object>> questions = judgeQuestionRepository
                    .findAllByOrderByProjectCategoryAscDisplayOrderAscIdAsc()
                    .stream()
                    .filter(question -> Boolean.TRUE.equals(question.getIsActive()))
                    .map(question -> {
                        Map<String, Object> row = new HashMap<>();
                        row.put("id", question.getId());
                        row.put("projectCategory", question.getProjectCategory());
                        row.put("projectCategoryDisplay", toDisplayCategory(question.getProjectCategory()));
                        row.put("questionKey", question.getQuestionKey());
                        row.put("label", question.getLabel());
                        row.put("description", question.getDescription() == null
                                ? fallbackQuestionDescription(question.getProjectCategory(), question.getQuestionKey(),
                                        question.getLabel())
                                : question.getDescription());
                        row.put("displayOrder", question.getDisplayOrder());
                        row.put("isActive", question.getIsActive());
                        return row;
                    })
                    .collect(Collectors.toList());

            return ResponseEntity.ok(okResponse("Judge questions retrieved successfully", questions));
        } catch (Exception e) {
            return ResponseEntity.status(500)
                    .body(errorResponse("Error retrieving judge questions: " + e.getMessage()));
        }
    }

    @PostMapping("/admins/judge-questions")
    @Transactional
    public ResponseEntity<BaseResponse> createAdminJudgeQuestion(@RequestBody Map<String, Object> req,
            HttpServletRequest request) {
        try {
            Admin currentAdmin = getCurrentAdminFromSession(request);
            if (currentAdmin == null) {
                return ResponseEntity.status(401).body(errorResponse("Unauthorized"));
            }
            if (!canCreateJudges(currentAdmin)) {
                return ResponseEntity.status(403)
                        .body(errorResponse("Insufficient permissions to create judge questions"));
            }

            String category = normalizeProjectCategory(
                    req.get("projectCategory") == null ? null : req.get("projectCategory").toString());
            String label = req.get("label") == null ? null : req.get("label").toString().trim();
            String questionKey = normalizeQuestionKey(
                    req.get("questionKey") == null ? null : req.get("questionKey").toString());
            String description = req.get("description") == null ? "" : req.get("description").toString().trim();

            if (category == null) {
                return ResponseEntity.badRequest().body(errorResponse("Valid project category is required"));
            }
            if (label == null || label.isEmpty()) {
                return ResponseEntity.badRequest().body(errorResponse("Question label is required"));
            }

            if (questionKey == null || questionKey.isEmpty()) {
                questionKey = normalizeQuestionKey(label);
            }
            if (questionKey == null || questionKey.isEmpty()) {
                return ResponseEntity.badRequest().body(errorResponse("Valid question key is required"));
            }

            if (judgeQuestionRepository.existsByProjectCategoryAndQuestionKeyAndIsActiveTrue(category, questionKey)) {
                return ResponseEntity.badRequest().body(errorResponse("Question key already exists for this category"));
            }

            Integer displayOrder = null;
            Object displayOrderObj = req.get("displayOrder");
            if (displayOrderObj instanceof Number displayOrderNumber) {
                displayOrder = displayOrderNumber.intValue();
            }
            if (displayOrder == null || displayOrder < 1) {
                displayOrder = judgeQuestionRepository
                        .findByProjectCategoryAndIsActiveTrueOrderByDisplayOrderAscIdAsc(category)
                        .size() + 1;
            }

            Timestamp now = new Timestamp(System.currentTimeMillis());
            JudgeQuestion question = new JudgeQuestion();
            question.setProjectCategory(category);
            question.setQuestionKey(questionKey);
            question.setLabel(label);
            question.setDescription(description);
            question.setDisplayOrder(displayOrder);
            question.setIsActive(true);
            question.setCreatedAt(now);
            question.setUpdatedAt(now);
            judgeQuestionRepository.save(question);

            Map<String, Object> data = new HashMap<>();
            data.put("id", question.getId());
            data.put("projectCategory", question.getProjectCategory());
            data.put("projectCategoryDisplay", toDisplayCategory(question.getProjectCategory()));
            data.put("questionKey", question.getQuestionKey());
            data.put("label", question.getLabel());
            data.put("description", question.getDescription());
            data.put("displayOrder", question.getDisplayOrder());
            return ResponseEntity.ok(okResponse("Judge question created successfully", data));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(errorResponse("Error creating judge question: " + e.getMessage()));
        }
    }

    @PutMapping("/admins/judge-questions/{questionId}")
    @Transactional
    public ResponseEntity<BaseResponse> updateAdminJudgeQuestion(@PathVariable("questionId") Long questionId,
            @RequestBody Map<String, Object> req,
            HttpServletRequest request) {
        try {
            Admin currentAdmin = getCurrentAdminFromSession(request);
            if (currentAdmin == null) {
                return ResponseEntity.status(401).body(errorResponse("Unauthorized"));
            }
            if (!canEditJudges(currentAdmin)) {
                return ResponseEntity.status(403)
                        .body(errorResponse("Insufficient permissions to update judge questions"));
            }

            JudgeQuestion question = judgeQuestionRepository.findById(questionId).orElse(null);
            if (question == null || !Boolean.TRUE.equals(question.getIsActive())) {
                return ResponseEntity.badRequest().body(errorResponse("Judge question not found"));
            }

            String targetCategory = question.getProjectCategory();
            if (req.get("projectCategory") != null) {
                String category = normalizeProjectCategory(req.get("projectCategory").toString());
                if (category == null) {
                    return ResponseEntity.badRequest().body(errorResponse("Invalid project category"));
                }
                targetCategory = category;
            }

            if (req.get("label") != null) {
                String label = req.get("label").toString().trim();
                if (label.isEmpty()) {
                    return ResponseEntity.badRequest().body(errorResponse("Question label cannot be empty"));
                }
                question.setLabel(label);
            }

            if (req.get("description") != null) {
                String description = req.get("description").toString().trim();
                question.setDescription(description);
            }

            String targetQuestionKey = question.getQuestionKey();
            if (req.get("questionKey") != null) {
                String questionKey = normalizeQuestionKey(req.get("questionKey").toString());
                if (questionKey == null || questionKey.isEmpty()) {
                    return ResponseEntity.badRequest().body(errorResponse("Invalid question key"));
                }
                targetQuestionKey = questionKey;
            }

            if ((!question.getQuestionKey().equals(targetQuestionKey)
                    || !question.getProjectCategory().equals(targetCategory))
                    && judgeQuestionRepository.existsByProjectCategoryAndQuestionKeyAndIsActiveTrue(
                            targetCategory, targetQuestionKey)) {
                return ResponseEntity.badRequest().body(errorResponse("Question key already exists for this category"));
            }

            question.setProjectCategory(targetCategory);
            question.setQuestionKey(targetQuestionKey);

            if (req.get("displayOrder") instanceof Number displayOrderNumber) {
                int displayOrder = displayOrderNumber.intValue();
                if (displayOrder < 1) {
                    return ResponseEntity.badRequest().body(errorResponse("displayOrder must be at least 1"));
                }
                question.setDisplayOrder(displayOrder);
            }

            question.setUpdatedAt(new Timestamp(System.currentTimeMillis()));
            judgeQuestionRepository.save(question);

            return ResponseEntity.ok(okResponse("Judge question updated successfully", null));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(errorResponse("Error updating judge question: " + e.getMessage()));
        }
    }

    @DeleteMapping("/admins/judge-questions/{questionId}")
    @Transactional
    public ResponseEntity<BaseResponse> deleteAdminJudgeQuestion(@PathVariable("questionId") Long questionId,
            HttpServletRequest request) {
        try {
            Admin currentAdmin = getCurrentAdminFromSession(request);
            if (currentAdmin == null) {
                return ResponseEntity.status(401).body(errorResponse("Unauthorized"));
            }
            if (!canEditJudges(currentAdmin)) {
                return ResponseEntity.status(403)
                        .body(errorResponse("Insufficient permissions to delete judge questions"));
            }

            JudgeQuestion question = judgeQuestionRepository.findById(questionId).orElse(null);
            if (question == null || !Boolean.TRUE.equals(question.getIsActive())) {
                return ResponseEntity.badRequest().body(errorResponse("Judge question not found"));
            }

            question.setIsActive(false);
            question.setUpdatedAt(new Timestamp(System.currentTimeMillis()));
            judgeQuestionRepository.save(question);

            return ResponseEntity.ok(okResponse("Judge question deleted successfully", null));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(errorResponse("Error deleting judge question: " + e.getMessage()));
        }
    }

    @PostMapping("/judges/login")
    public ResponseEntity<BaseResponse> judgeLogin(@RequestBody JudgeLoginRequest req,
            HttpServletRequest request) {
        try {
            String code = req.getCode() == null ? "" : req.getCode().trim();
            if (code.isEmpty()) {
                return ResponseEntity.badRequest().body(errorResponse("Judge code is required"));
            }

            Judge judge = judgeRepository.findByLoginCodeAndIsActiveTrue(code).orElse(null);
            if (judge == null) {
                return ResponseEntity.status(401).body(errorResponse("Invalid judge code"));
            }

            HttpSession session = request.getSession(true);
            session.setAttribute(JUDGE_SESSION_KEY, judge.getId());

            Map<String, Object> data = new HashMap<>();
            data.put("id", judge.getId());
            data.put("name", judge.getName());
            data.put("email", judge.getEmail());
            data.put("authHash", createJudgeAuthToken(judge));
            return ResponseEntity.ok(okResponse("Judge login successful", data));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(errorResponse("Error during judge login: " + e.getMessage()));
        }
    }

    @GetMapping("/judges/me")
    public ResponseEntity<BaseResponse> judgeMe(HttpServletRequest request) {
        try {
            Judge judge = getCurrentJudge(request);
            if (judge == null) {
                return ResponseEntity.status(401).body(errorResponse("Judge is not logged in"));
            }

            Map<String, Object> data = new HashMap<>();
            data.put("id", judge.getId());
            data.put("name", judge.getName());
            data.put("email", judge.getEmail());
            data.put("isActive", judge.getIsActive());
            data.put("authHash", createJudgeAuthToken(judge));
            return ResponseEntity.ok(okResponse("Judge is logged in", data));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(errorResponse("Error checking judge session: " + e.getMessage()));
        }
    }

    @PostMapping("/judges/logout")
    public ResponseEntity<BaseResponse> judgeLogout(HttpServletRequest request) {
        try {
            HttpSession session = request.getSession(false);
            if (session != null) {
                session.removeAttribute(JUDGE_SESSION_KEY);
            }
            return ResponseEntity.ok(okResponse("Judge logout successful", null));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(errorResponse("Error during judge logout: " + e.getMessage()));
        }
    }

    @GetMapping("/judges/questions/{projectCategory}")
    public ResponseEntity<BaseResponse> getJudgeQuestions(@PathVariable("projectCategory") String projectCategory,
            HttpServletRequest request) {
        try {
            Judge judge = getCurrentJudge(request);
            if (judge == null) {
                return ResponseEntity.status(401).body(errorResponse("Unauthorized"));
            }

            String normalizedCategory = normalizeProjectCategory(projectCategory);
            if (normalizedCategory == null) {
                return ResponseEntity.badRequest().body(errorResponse("Invalid project category"));
            }

            List<Map<String, String>> questions = questionSetForCategory(normalizedCategory);
            Map<String, Object> data = new HashMap<>();
            data.put("projectCategory", normalizedCategory);
            data.put("projectCategoryDisplay", toDisplayCategory(normalizedCategory));
            data.put("questions", questions);
            return ResponseEntity.ok(okResponse("Question set retrieved successfully", data));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(errorResponse("Error retrieving question set: " + e.getMessage()));
        }
    }

    @GetMapping("/judges/teams")
    public ResponseEntity<BaseResponse> getJudgeTeams(HttpServletRequest request) {
        try {
            Judge judge = getCurrentJudge(request);
            if (judge == null) {
                return ResponseEntity.status(401).body(errorResponse("Unauthorized"));
            }

            List<Map<String, Object>> teams = teamRepository.findAllByOrderByTotalPointsDesc().stream().map(team -> {
                Map<String, Object> row = new HashMap<>();
                row.put("id", team.getId());
                row.put("name", team.getName());
                row.put("projectCategory", team.getProjectCategory());
                row.put("projectCategoryDisplay", toDisplayCategory(team.getProjectCategory()));
                return row;
            }).collect(Collectors.toList());

            return ResponseEntity.ok(okResponse("Teams retrieved successfully", teams));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(errorResponse("Error retrieving teams: " + e.getMessage()));
        }
    }

    @GetMapping("/judges/teams/status")
    public ResponseEntity<BaseResponse> getJudgeTeamsStatus(HttpServletRequest request) {
        try {
            Judge judge = getCurrentJudge(request);
            if (judge == null) {
                return ResponseEntity.status(401).body(errorResponse("Unauthorized"));
            }

            Set<Long> judgedTeamIds = judgeSubmissionRepository.findByJudgeIdAndIsDraftFalse(judge.getId()).stream()
                    .map(JudgeSubmission::getTeamId)
                    .collect(Collectors.toSet());

            List<Map<String, Object>> judged = new ArrayList<>();
            List<Map<String, Object>> notJudged = new ArrayList<>();
            for (Team team : teamRepository.findAllByOrderByTotalPointsDesc()) {
                Map<String, Object> row = new HashMap<>();
                row.put("id", team.getId());
                row.put("name", team.getName());
                row.put("projectCategory", team.getProjectCategory());
                row.put("projectCategoryDisplay", toDisplayCategory(team.getProjectCategory()));
                if (judgedTeamIds.contains(team.getId())) {
                    judged.add(row);
                } else {
                    notJudged.add(row);
                }
            }

            Map<String, Object> data = new HashMap<>();
            data.put("judged", judged);
            data.put("notJudged", notJudged);
            data.put("judgedCount", judged.size());
            data.put("notJudgedCount", notJudged.size());
            return ResponseEntity.ok(okResponse("Judge team status retrieved successfully", data));
        } catch (Exception e) {
            return ResponseEntity.status(500)
                    .body(errorResponse("Error retrieving judge team status: " + e.getMessage()));
        }
    }

    @GetMapping("/judges/submissions/{teamId}")
    public ResponseEntity<BaseResponse> getJudgeSubmissionByTeam(@PathVariable("teamId") Long teamId,
            HttpServletRequest request) {
        try {
            Judge judge = getCurrentJudge(request);
            if (judge == null) {
                return ResponseEntity.status(401).body(errorResponse("Unauthorized"));
            }

            JudgeSubmission submission = judgeSubmissionRepository.findByJudgeIdAndTeamId(judge.getId(), teamId)
                    .orElse(null);
            if (submission == null) {
                return ResponseEntity.ok(okResponse("No submission exists for this team", null));
            }

            Map<String, Object> data = new HashMap<>();
            data.put("id", submission.getId());
            data.put("teamId", submission.getTeamId());
            data.put("projectCategory", submission.getProjectCategory());
            data.put("comments", submission.getComments());
            data.put("isDraft", submission.getIsDraft());
            data.put("submittedAt", submission.getSubmittedAt());
            data.put("totalPoints", submission.getTotalPoints());
            data.put("answers", objectMapper.readValue(submission.getAnswersJson(), Map.class));

            return ResponseEntity.ok(okResponse("Submission retrieved successfully", data));
        } catch (RuntimeException e) {
            return ResponseEntity.status(500).body(errorResponse("Error retrieving submission: " + e.getMessage()));
        }
    }

    @PostMapping("/judges/submissions/draft")
    @Transactional
    public ResponseEntity<BaseResponse> saveJudgeDraft(@RequestBody JudgeSubmissionUpsertRequest req,
            HttpServletRequest request) {
        return upsertJudgeSubmission(req, request, true);
    }

    @PostMapping("/judges/submissions/submit")
    @Transactional
    public ResponseEntity<BaseResponse> submitJudgeEvaluation(@RequestBody JudgeSubmissionUpsertRequest req,
            HttpServletRequest request) {
        return upsertJudgeSubmission(req, request, false);
    }

    private ResponseEntity<BaseResponse> upsertJudgeSubmission(JudgeSubmissionUpsertRequest req,
            HttpServletRequest request,
            boolean isDraft) {
        try {
            Judge judge = getCurrentJudge(request);
            if (judge == null) {
                return ResponseEntity.status(401).body(errorResponse("Unauthorized"));
            }

            if (req.getTeamId() == null) {
                return ResponseEntity.badRequest().body(errorResponse("teamId is required"));
            }
            Team team = teamRepository.findById(req.getTeamId()).orElse(null);
            if (team == null) {
                return ResponseEntity.badRequest().body(errorResponse("Team not found"));
            }

            String normalizedCategory = normalizeProjectCategory(team.getProjectCategory());
            if (normalizedCategory == null) {
                return ResponseEntity.badRequest()
                        .body(errorResponse("Team project category must be set by admin before judging"));
            }

            List<Map<String, String>> questionSet = questionSetForCategory(normalizedCategory);
            Set<String> requiredIds = questionSet.stream().map(question -> question.get("id"))
                    .collect(Collectors.toSet());

            Map<String, Integer> answers = req.getAnswers() == null ? new HashMap<>() : req.getAnswers();
            for (Map.Entry<String, Integer> entry : answers.entrySet()) {
                Integer score = entry.getValue();
                if (score == null || score < 0 || score > 10) {
                    return ResponseEntity.badRequest()
                            .body(errorResponse("Scores must be whole integers between 0 and 10"));
                }
            }

            if (!isDraft) {
                if (answers.isEmpty()) {
                    return ResponseEntity.badRequest()
                            .body(errorResponse("Final submission requires all question scores"));
                }
                if (!answers.keySet().containsAll(requiredIds)) {
                    return ResponseEntity.badRequest()
                            .body(errorResponse("Final submission must include all required questions"));
                }
            }

            JudgeSubmission submission = judgeSubmissionRepository.findByJudgeIdAndTeamId(judge.getId(), team.getId())
                    .orElseGet(JudgeSubmission::new);
            boolean isNew = submission.getId() == null;
            Timestamp now = new Timestamp(System.currentTimeMillis());

            submission.setJudgeId(judge.getId());
            submission.setTeamId(team.getId());
            submission.setProjectCategory(normalizedCategory);
            submission.setAnswersJson(objectMapper.writeValueAsString(answers));
            submission.setComments(req.getComments() == null ? null : req.getComments().trim());
            submission.setIsDraft(isDraft);
            submission.setSubmittedAt(isDraft ? null : now);
            submission.setTotalPoints(computeTotalPoints(answers));
            submission.setUpdatedAt(now);
            if (isNew) {
                submission.setCreatedAt(now);
            }

            judgeSubmissionRepository.save(submission);

            Map<String, Object> data = new HashMap<>();
            data.put("submissionId", submission.getId());
            data.put("teamId", submission.getTeamId());
            data.put("isDraft", submission.getIsDraft());
            data.put("submittedAt", submission.getSubmittedAt());
            data.put("totalPoints", submission.getTotalPoints());

            return ResponseEntity
                    .ok(okResponse(isDraft ? "Draft saved successfully" : "Submission saved successfully", data));
        } catch (RuntimeException e) {
            return ResponseEntity.status(500).body(errorResponse("Error saving submission: " + e.getMessage()));
        }
    }

    // #endregion Judge

    private TeamMember pickNextCaptain(List<TeamMember> members) {
        if (members == null || members.isEmpty()) {
            return null;
        }

        int highestRank = -1;
        List<TeamMember> candidates = new java.util.ArrayList<>();

        for (TeamMember member : members) {
            int currentRank = getLeadershipRank(member);
            if (currentRank > highestRank) {
                highestRank = currentRank;
                candidates.clear();
                candidates.add(member);
            } else if (currentRank == highestRank) {
                candidates.add(member);
            }
        }

        if (candidates.size() == 1) {
            return candidates.get(0);
        }

        return candidates.get(random.nextInt(candidates.size()));
    }

    private int getLeadershipRank(TeamMember member) {
        if (Boolean.TRUE.equals(member.getIsCaptain())) {
            return 2;
        }
        if (Boolean.TRUE.equals(member.getIsViceCaptain())) {
            return 1;
        }
        return 0;
    }

    // #region Challenge
    @GetMapping("/challenges")
    public ResponseEntity<BaseResponse> listChallenges() {
        try {
            List<Challenge> challenges = challengeRepository.findAll();
            BaseResponse resp = new BaseResponse();
            resp.setSuccess(true);
            resp.setMessage("Challenges retrieved successfully");
            resp.setData(challenges);
            return ResponseEntity.ok(resp);
        } catch (DataAccessException | IllegalArgumentException e) {
            BaseResponse resp = new BaseResponse();
            resp.setSuccess(false);
            resp.setMessage("Error retrieving challenges: " + e.getMessage());
            resp.setData(Collections.emptyList());
            return ResponseEntity.status(500).body(resp);
        }
    }

    // #endregion Challenge
    // #region Resume
    private MediaType getResumeMediaType(Path resumePath) {
        try {
            String detectedType = Files.probeContentType(resumePath);
            if (detectedType != null && !detectedType.isBlank()) {
                return MediaType.parseMediaType(detectedType);
            }
        } catch (IOException | IllegalArgumentException e) {
            logger.warn("Unable to detect resume content type for {}: {}", resumePath, e.getMessage());
        }

        String lower = resumePath.getFileName().toString().toLowerCase();
        if (lower.endsWith(".pdf")) {
            return MediaType.APPLICATION_PDF;
        }
        if (lower.endsWith(".doc")) {
            return MediaType.parseMediaType("application/msword");
        }
        if (lower.endsWith(".docx")) {
            return MediaType
                    .parseMediaType("application/vnd.openxmlformats-officedocument.wordprocessingml.document");
        }
        return MediaType.APPLICATION_OCTET_STREAM;
    }

    private Path resolveResumePath(String resumeFilePath) {
        Path storedPath = Paths.get(resumeFilePath).normalize();
        if (Files.exists(storedPath) && Files.isRegularFile(storedPath)) {
            return storedPath;
        }

        String fileName = storedPath.getFileName() != null ? storedPath.getFileName().toString() : null;
        if (fileName == null || fileName.isBlank()) {
            return storedPath;
        }

        Path uploadPath = Paths.get(UPLOAD_DIR, fileName).normalize();
        if (Files.exists(uploadPath) && Files.isRegularFile(uploadPath)) {
            logger.info("Resolved legacy resume path {} to {}", storedPath, uploadPath);
            return uploadPath;
        }

        return storedPath;
    }

    private ResponseEntity<byte[]> buildResumeResponse(Long userId, boolean forceDownload) {
        try {
            Registration registration = registrationRepository.findById(userId).orElse(null);
            if (registration == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(null);
            }

            String resumeFilePath = registration.getResume();
            if (resumeFilePath == null || resumeFilePath.trim().isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(null);
            }

            Path resumePath = resolveResumePath(resumeFilePath);
            if (!Files.exists(resumePath) || !Files.isRegularFile(resumePath)) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(null);
            }

            byte[] resumeData = Files.readAllBytes(resumePath);
            String fileName = resumePath.getFileName().toString().replace("\"", "");
            String dispositionType = forceDownload ? "attachment" : "inline";

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(getResumeMediaType(resumePath));
            headers.setContentLength(resumeData.length);
            headers.set(HttpHeaders.CONTENT_DISPOSITION, dispositionType + "; filename=\"" + fileName + "\"");

            return new ResponseEntity<>(resumeData, headers, HttpStatus.OK);
        } catch (IOException | DataAccessException | IllegalArgumentException e) {
            logger.error("Error serving resume for userId {}: {}", userId, e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
        }
    }

    @GetMapping("/resumes/{userId}")
    public ResponseEntity<byte[]> getResumeByUserId(@PathVariable("userId") Long userId) {
        return buildResumeResponse(userId, false);
    }

    @GetMapping("/resumes/{userId}/download")
    public ResponseEntity<byte[]> downloadResumeByUserId(@PathVariable("userId") Long userId) {
        return buildResumeResponse(userId, true);
    }
}

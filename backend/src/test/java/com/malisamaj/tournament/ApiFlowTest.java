package com.malisamaj.tournament;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockMultipartHttpServletRequestBuilder;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Walks through the important flows against an in-memory database:
 * registration validation, login, role protection, admin approval, manual payment verification,
 * auction eligibility rules, public player list privacy, Excel export and closing registration.
 * Tests run in order because later steps use data created by earlier ones.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class ApiFlowTest {

    private static final String PLAYER_MOBILE = "9876543210";
    private static final String PLAYER_PASSWORD = "Secret@123";

    @Autowired
    private MockMvc mvc;
    @Autowired
    private ObjectMapper om;

    private static String playerToken;
    private static String adminToken;
    private static long registrationId;
    private static long paymentId;
    private static long playerId;

    // ---------- helpers ----------

    private byte[] png() throws Exception {
        BufferedImage image = new BufferedImage(120, 120, BufferedImage.TYPE_INT_RGB);
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ImageIO.write(image, "png", out);
        return out.toByteArray();
    }

    private Map<String, Object> validData(String mobile) {
        Map<String, Object> d = new LinkedHashMap<>();
        d.put("fullName", "Rahul Mali");
        d.put("mobile", mobile);
        d.put("dateOfBirth", "1998-05-17");
        d.put("email", "rahul@example.com");
        d.put("address", "Flat 4, MG Road, Pune");
        d.put("city", "Pune");
        d.put("tshirtSize", "L");
        d.put("playingRole", "ALL_ROUNDER");
        d.put("battingStyle", "RIGHT_HANDED");
        d.put("bowlingStyle", "RIGHT_ARM_MEDIUM");
        d.put("password", PLAYER_PASSWORD);
        d.put("confirmPassword", PLAYER_PASSWORD);
        d.put("agreedToRules", true);
        return d;
    }

    private MockMultipartHttpServletRequestBuilder registerRequest(Map<String, Object> data, MockMultipartFile photo)
            throws Exception {
        MockMultipartHttpServletRequestBuilder builder = multipart("/api/auth/register")
                .file(new MockMultipartFile("data", "", "application/json", om.writeValueAsBytes(data)));
        if (photo != null) {
            builder.file(photo);
        }
        return builder;
    }

    private MockMultipartFile goodPhoto() throws Exception {
        return new MockMultipartFile("photo", "me.png", "image/png", png());
    }

    private String json(Map<String, Object> map) throws Exception {
        return om.writeValueAsString(map);
    }

    private JsonNode read(MvcResult result) throws Exception {
        return om.readTree(result.getResponse().getContentAsString());
    }

    // ---------- registration validation ----------

    @Test
    @Order(1)
    void registerWithoutPhotoIsRejected() throws Exception {
        mvc.perform(registerRequest(validData("9000000001"), null))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.photo").exists());
    }

    @Test
    @Order(2)
    void registerWithMismatchedPasswordsIsRejected() throws Exception {
        Map<String, Object> data = validData("9000000002");
        data.put("confirmPassword", "Different@123");
        mvc.perform(registerRequest(data, goodPhoto()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.confirmPassword").exists());
    }

    @Test
    @Order(3)
    void registerWithInvalidMobileIsRejected() throws Exception {
        mvc.perform(registerRequest(validData("12345"), goodPhoto()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.mobile").exists());
    }

    @Test
    @Order(4)
    void registerWithoutAgreeingToRulesIsRejected() throws Exception {
        Map<String, Object> data = validData("9000000004");
        data.put("agreedToRules", false);
        mvc.perform(registerRequest(data, goodPhoto()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.agreedToRules").exists());
    }

    @Test
    @Order(5)
    void fakeImageIsRejected() throws Exception {
        MockMultipartFile fake = new MockMultipartFile("photo", "evil.png", "image/png", "not an image".getBytes());
        mvc.perform(registerRequest(validData("9000000005"), fake))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.photo").exists());
    }

    @Test
    @Order(6)
    void wrongFileTypeIsRejected() throws Exception {
        MockMultipartFile gif = new MockMultipartFile("photo", "me.gif", "image/gif", png());
        mvc.perform(registerRequest(validData("9000000006"), gif))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.photo").exists());
    }

    @Test
    @Order(7)
    void photoLargerThan2MbIsRejected() throws Exception {
        byte[] big = new byte[2 * 1024 * 1024 + 1];
        MockMultipartFile tooBig = new MockMultipartFile("photo", "big.png", "image/png", big);
        mvc.perform(registerRequest(validData("9000000007"), tooBig))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.photo").exists());
    }

    // ---------- registration + login ----------

    @Test
    @Order(10)
    void playerCanRegister() throws Exception {
        MvcResult result = mvc.perform(registerRequest(validData(PLAYER_MOBILE), goodPhoto()))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(jsonPath("$.role").value("PLAYER"))
                .andReturn();
        playerToken = read(result).get("token").asText();
    }

    @Test
    @Order(11)
    void duplicateMobileIsRejected() throws Exception {
        mvc.perform(registerRequest(validData(PLAYER_MOBILE), goodPhoto()))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.fieldErrors.mobile").exists());
    }

    @Test
    @Order(12)
    void loginWithWrongPasswordFails() throws Exception {
        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("username", PLAYER_MOBILE, "password", "wrong-password"))))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @Order(13)
    void loginWithCorrectPasswordWorks() throws Exception {
        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("username", PLAYER_MOBILE, "password", PLAYER_PASSWORD))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(jsonPath("$.name").value("Rahul Mali"));
    }

    @Test
    @Order(14)
    void newRegistrationStartsPending() throws Exception {
        MvcResult result = mvc.perform(get("/api/registrations/me")
                        .header("Authorization", "Bearer " + playerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("PENDING"))
                .andExpect(jsonPath("$.auctionEligibility").value("PENDING"))
                .andExpect(jsonPath("$.payment.status").value("PENDING"))
                .andExpect(jsonPath("$.payment.amount").value(300))
                .andReturn();
        JsonNode node = read(result);
        assertTrue(node.get("registrationNumber").asText().startsWith("MS27-"));
        registrationId = node.get("registrationId").asLong();
        playerId = node.get("player").get("id").asLong();
    }

    @Test
    @Order(15)
    void profileEndpointWorksForPlayer() throws Exception {
        mvc.perform(get("/api/players/me").header("Authorization", "Bearer " + playerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.mobile").value(PLAYER_MOBILE));
    }

    // ---------- role protection ----------

    @Test
    @Order(20)
    void playerCannotUseAdminApis() throws Exception {
        mvc.perform(get("/api/admin/dashboard").header("Authorization", "Bearer " + playerToken))
                .andExpect(status().isForbidden());
    }

    @Test
    @Order(21)
    void adminApisNeedLogin() throws Exception {
        mvc.perform(get("/api/admin/dashboard")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/registrations/me")).andExpect(status().isUnauthorized());
    }

    @Test
    @Order(22)
    void playerCredentialsDoNotWorkOnAdminLogin() throws Exception {
        mvc.perform(post("/api/auth/admin/login").contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("username", PLAYER_MOBILE, "password", PLAYER_PASSWORD))))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @Order(23)
    void adminCredentialsDoNotWorkOnPlayerLogin() throws Exception {
        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("username", "testadmin", "password", "TestAdminPass123"))))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @Order(24)
    void adminCanLogIn() throws Exception {
        MvcResult result = mvc.perform(post("/api/auth/admin/login").contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("username", "testadmin", "password", "TestAdminPass123"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.role").value("ADMIN"))
                .andReturn();
        adminToken = read(result).get("token").asText();
    }

    // ---------- admin dashboard, approval, payment, eligibility ----------

    @Test
    @Order(30)
    void publicListIsEmptyBeforeApproval() throws Exception {
        mvc.perform(get("/api/players"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(0));
        mvc.perform(get("/api/players/" + playerId)).andExpect(status().isNotFound());
    }

    @Test
    @Order(31)
    void adminDashboardShowsCounts() throws Exception {
        mvc.perform(get("/api/admin/dashboard").header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalPlayers").value(1))
                .andExpect(jsonPath("$.pendingRegistrations").value(1))
                .andExpect(jsonPath("$.approvedRegistrations").value(0))
                .andExpect(jsonPath("$.tshirtDistribution.L").value(1))
                .andExpect(jsonPath("$.tshirtDistribution.S").value(0));
    }

    @Test
    @Order(32)
    void adminCanSearchAndFilterPlayers() throws Exception {
        MvcResult result = mvc.perform(get("/api/admin/players")
                        .param("search", PLAYER_MOBILE)
                        .param("role", "ALL_ROUNDER")
                        .param("tshirtSize", "L")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.content[0].address").value("Flat 4, MG Road, Pune"))
                .andReturn();
        paymentId = read(result).get("content").get(0).get("paymentId").asLong();

        mvc.perform(get("/api/admin/players").param("role", "BOWLER")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(jsonPath("$.totalElements").value(0));
    }

    @Test
    @Order(33)
    void cannotMarkEligibleBeforeApprovalAndPayment() throws Exception {
        mvc.perform(put("/api/admin/registrations/" + registrationId + "/eligibility")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("eligibility", "ELIGIBLE"))))
                .andExpect(status().isBadRequest());
    }

    @Test
    @Order(34)
    void adminCanApprove() throws Exception {
        mvc.perform(put("/api/admin/registrations/" + registrationId + "/approve")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.registrationStatus").value("APPROVED"));
    }

    @Test
    @Order(35)
    void stillNotEligibleWithoutPayment() throws Exception {
        mvc.perform(put("/api/admin/registrations/" + registrationId + "/eligibility")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("eligibility", "ELIGIBLE"))))
                .andExpect(status().isBadRequest());
    }

   
  
    @Test
    @Order(36)
    void adminCanVerifyPaymentWithoutReference() throws Exception {
        mvc.perform(put("/api/admin/payments/" + paymentId + "/status")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("status", "PAID"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paymentStatus").value("PAID"));
    }



    @Test
    @Order(37)
    void adminCanVerifyPayment() throws Exception {
        mvc.perform(put("/api/admin/payments/" + paymentId + "/status")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("status", "PAID", "reference", "UPI-123456"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paymentStatus").value("PAID"));
    }

    @Test
    @Order(38)
    void adminCanMarkEligibleAfterApprovalAndPayment() throws Exception {
        mvc.perform(put("/api/admin/registrations/" + registrationId + "/eligibility")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("eligibility", "ELIGIBLE"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.auctionEligibility").value("ELIGIBLE"));
    }

    @Test
    @Order(39)
    void playerDashboardReflectsAdminDecisions() throws Exception {
        mvc.perform(get("/api/registrations/me").header("Authorization", "Bearer " + playerToken))
                .andExpect(jsonPath("$.status").value("APPROVED"))
                .andExpect(jsonPath("$.payment.status").value("PAID"))
                .andExpect(jsonPath("$.auctionEligibility").value("ELIGIBLE"));
    }

    // ---------- public list privacy ----------

    @Test
    @Order(40)
    void publicListShowsOnlySafeFields() throws Exception {
        MvcResult result = mvc.perform(get("/api/players"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.content[0].fullName").value("Rahul Mali"))
                .andExpect(jsonPath("$.content[0].mobile").doesNotExist())
                .andExpect(jsonPath("$.content[0].address").doesNotExist())
                .andExpect(jsonPath("$.content[0].email").doesNotExist())
                .andExpect(jsonPath("$.content[0].dateOfBirth").doesNotExist())
                .andReturn();
        String body = result.getResponse().getContentAsString();
        assertFalse(body.contains(PLAYER_MOBILE), "mobile number must never appear in the public list");
        assertFalse(body.contains("UPI-123456"), "payment details must never appear in the public list");
        assertFalse(body.toLowerCase().contains("password"));
    }

    @Test
    @Order(41)
    void publicSearchWorksByNameButNotByMobile() throws Exception {
        mvc.perform(get("/api/players").param("search", "rahul"))
                .andExpect(jsonPath("$.totalElements").value(1));
        mvc.perform(get("/api/players").param("search", PLAYER_MOBILE))
                .andExpect(jsonPath("$.totalElements").value(0));
    }

    // ---------- export, photo, settings ----------

    @Test
    @Order(50)
    void adminCanExportExcel() throws Exception {
        MvcResult result = mvc.perform(get("/api/admin/players/export")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andReturn();
        byte[] bytes = result.getResponse().getContentAsByteArray();
        assertTrue(bytes.length > 100);
        assertEquals('P', bytes[0]); // an .xlsx file is a zip archive: starts with "PK"
        assertEquals('K', bytes[1]);
    }

    @Test
    @Order(51)
    void playerCanChangeOnlyThePhoto() throws Exception {
        mvc.perform(multipart("/api/players/me/photo").file(goodPhoto())
                        .with(request -> {
                            request.setMethod("PUT");
                            return request;
                        })
                        .header("Authorization", "Bearer " + playerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.photoUrl").isNotEmpty());
    }

    @Test
    @Order(52)
    void imageUploadNeedsLogin() throws Exception {
        mvc.perform(multipart("/api/images/upload")
                        .file(new MockMultipartFile("file", "me.png", "image/png", png())))
                .andExpect(status().isUnauthorized());
        mvc.perform(multipart("/api/images/upload")
                        .file(new MockMultipartFile("file", "me.png", "image/png", png()))
                        .header("Authorization", "Bearer " + playerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.url").isNotEmpty())
                .andExpect(jsonPath("$.publicId").isNotEmpty());
    }

    @Test
    @Order(60)
    void changingPaymentBackResetsEligibility() throws Exception {
        mvc.perform(put("/api/admin/payments/" + paymentId + "/status")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("status", "PENDING"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paymentStatus").value("PENDING"))
                .andExpect(jsonPath("$.auctionEligibility").value("PENDING"));
    }

    @Test
    @Order(70)
    void adminCanCloseRegistrationAndNewPlayersAreBlocked() throws Exception {
        Map<String, Object> closed = new LinkedHashMap<>();
        closed.put("tournamentDate", "20 - 30 FEB 2027");
        closed.put("tournamentLocation", "MUMBAI, MAHARASHTRA");
        closed.put("registrationOpen", false);
        closed.put("rules", "Rule one\nRule two");
        mvc.perform(put("/api/admin/settings")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(closed)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.registrationOpen").value(false));

        mvc.perform(get("/api/public/settings"))
                .andExpect(jsonPath("$.registrationOpen").value(false))
                .andExpect(jsonPath("$.tournamentLocation").value("MUMBAI, MAHARASHTRA"))
                .andExpect(jsonPath("$.registrationFee").value(300));

        mvc.perform(registerRequest(validData("9111111111"), goodPhoto()))
                .andExpect(status().isForbidden());

        closed.put("registrationOpen", true);
        mvc.perform(put("/api/admin/settings")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(closed)))
                .andExpect(status().isOk());
    }

    @Test
    @Order(80)
    void tooManyFailedLoginsAreBlocked() throws Exception {
        for (int i = 0; i < 5; i++) {
            mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                            .content(json(Map.of("username", "9222222222", "password", "bad-password"))))
                    .andExpect(status().isUnauthorized());
        }
        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("username", "9222222222", "password", "bad-password"))))
                .andExpect(status().isTooManyRequests());
    }
}

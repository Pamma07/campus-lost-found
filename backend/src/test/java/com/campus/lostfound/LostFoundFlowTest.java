package com.campus.lostfound;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("h2")
class LostFoundFlowTest {
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;

    private String register(String name, String email) throws Exception {
        MvcResult r = mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"" + name + "\",\"email\":\"" + email + "\",\"password\":\"secret123\"}"))
                .andExpect(status().isCreated()).andReturn();
        return json.readTree(r.getResponse().getContentAsString()).get("token").asText();
    }

    private MockHttpServletRequestBuilder auth(MockHttpServletRequestBuilder b, String token) {
        return b.header("Authorization", "Bearer " + token);
    }

    @Test
    void fullClaimFlow() throws Exception {
        String owner = register("Owner", "owner@test.com");
        String finder = register("Finder", "finder@test.com");

        // anonymous cannot post, but can browse
        mvc.perform(post("/api/items").contentType(MediaType.APPLICATION_JSON).content("{}")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/items")).andExpect(status().isOk());

        // owner posts a found item
        MvcResult created = mvc.perform(auth(post("/api/items"), owner).contentType(MediaType.APPLICATION_JSON)
                .content("{\"title\":\"Blue water bottle\",\"type\":\"FOUND\",\"location\":\"Library\"}"))
                .andExpect(status().isCreated()).andReturn();
        long itemId = json.readTree(created.getResponse().getContentAsString()).get("id").asLong();

        // search works
        MvcResult found = mvc.perform(get("/api/items?q=bottle&type=FOUND")).andExpect(status().isOk()).andReturn();
        assertEquals(1, json.readTree(found.getResponse().getContentAsString()).size());

        // cannot claim own post
        mvc.perform(auth(post("/api/items/" + itemId + "/claims"), owner).contentType(MediaType.APPLICATION_JSON)
                .content("{\"message\":\"mine\"}")).andExpect(status().isBadRequest());

        // other user claims; duplicate claim rejected
        MvcResult claim = mvc.perform(auth(post("/api/items/" + itemId + "/claims"), finder).contentType(MediaType.APPLICATION_JSON)
                .content("{\"message\":\"It has a sticker on the bottom\"}")).andExpect(status().isCreated())
                .andExpect(jsonPath("$.claimantEmail").doesNotExist()).andReturn();
        mvc.perform(auth(post("/api/items/" + itemId + "/claims"), finder).contentType(MediaType.APPLICATION_JSON)
                .content("{\"message\":\"again\"}")).andExpect(status().isConflict());
        long claimId = json.readTree(claim.getResponse().getContentAsString()).get("id").asLong();

        // claimant cannot see or approve; owner can
        mvc.perform(auth(get("/api/items/" + itemId + "/claims"), finder)).andExpect(status().isForbidden());
        mvc.perform(auth(put("/api/claims/" + claimId + "/approve"), finder)).andExpect(status().isForbidden());
        mvc.perform(auth(put("/api/claims/" + claimId + "/approve"), owner)).andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("APPROVED"))
                .andExpect(jsonPath("$.claimantEmail").value("finder@test.com"));

        // item is now RETURNED
        mvc.perform(get("/api/items/" + itemId)).andExpect(jsonPath("$.status").value("RETURNED"));
    }

    @Test
    void adminAndValidation() throws Exception {
        MvcResult login = mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                .content("{\"email\":\"admin@campus.com\",\"password\":\"admin123\"}")).andExpect(status().isOk()).andReturn();
        JsonNode body = json.readTree(login.getResponse().getContentAsString());
        assertEquals("ADMIN", body.get("role").asText());

        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                .content("{\"email\":\"admin@campus.com\",\"password\":\"wrong\"}")).andExpect(status().isUnauthorized());
        mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"\",\"email\":\"bad\",\"password\":\"1\"}")).andExpect(status().isBadRequest());
        mvc.perform(get("/api/stats")).andExpect(status().isOk());
    }
}

package com.muzikapp;

import com.muzikapp.dto.DeezerDtos.ArtistDto;
import com.muzikapp.dto.DeezerDtos.TrackDto;
import com.muzikapp.service.DeezerClient;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.hasSize;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Uçtan uca API testi: kayıt -> giriş -> liste CRUD -> şarkı ekleme -> beğeni -> yetki kontrolleri.
 * Deezer çağrıları @MockitoBean ile sahte (mock) yanıtlarla değiştirilir; test internet gerektirmez.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ApiFlowTest {

    @Autowired
    MockMvc mvc;

    @MockitoBean
    DeezerClient deezer;

    private MockHttpSession register(String username) throws Exception {
        MockHttpSession session = new MockHttpSession();
        mvc.perform(post("/api/auth/register").session(session).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username":"%s","email":"%s@test.com","password":"secret123"}
                                """.formatted(username, username)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.username").value(username));
        return session;
    }

    @Test
    void anonymousCannotAccessApi() throws Exception {
        mvc.perform(get("/api/playlists/mine")).andExpect(status().isUnauthorized());
        mvc.perform(get("/admin").accept(MediaType.TEXT_HTML))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("**/login"));
    }

    @Test
    void wrongPasswordIsRejected() throws Exception {
        register("ayse");
        mvc.perform(post("/api/auth/login").with(csrf()).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"ayse\",\"password\":\"yanlis\"}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void playlistCrudFlow() throws Exception {
        when(deezer.getTrack(3135556L)).thenReturn(new TrackDto(3135556L, "Harder Better Faster Stronger",
                224, "http://preview", 27L, "Daft Punk", "Discovery", "http://cover"));
        when(deezer.getArtist(27L)).thenReturn(new ArtistDto(27L, "Daft Punk", "http://pic", 1000L, 10));

        MockHttpSession owner = register("mehmet");

        // CREATE
        String body = mvc.perform(post("/api/playlists").session(owner).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Yol Şarkıları\",\"description\":\"test\",\"publicList\":true}"))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        String id = body.replaceAll(".*\"id\":(\\d+).*", "$1");

        // Şarkı ekle (Deezer'dan çekilip tracks tablosuna kaydedilir)
        mvc.perform(post("/api/playlists/" + id + "/tracks").session(owner).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).content("{\"deezerTrackId\":3135556}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tracks", hasSize(1)))
                .andExpect(jsonPath("$.tracks[0].artistName").value("Daft Punk"));

        // Aynı şarkı ikinci kez eklenemez
        mvc.perform(post("/api/playlists/" + id + "/tracks").session(owner).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).content("{\"deezerTrackId\":3135556}"))
                .andExpect(status().isConflict());

        // UPDATE
        mvc.perform(put("/api/playlists/" + id).session(owner).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Yeni Ad\",\"description\":null,\"publicList\":true}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Yeni Ad"));

        // Başka kullanıcı: beğenebilir ama değiştiremez / silemez
        MockHttpSession other = register("zeynep");
        mvc.perform(post("/api/playlists/" + id + "/like").session(other).with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.likeCount").value(1))
                .andExpect(jsonPath("$.likedByMe").value(true));
        mvc.perform(put("/api/playlists/" + id).session(other).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"hack\",\"publicList\":true}"))
                .andExpect(status().isForbidden());
        mvc.perform(delete("/api/playlists/" + id).session(other).with(csrf()))
                .andExpect(status().isForbidden());

        // Takip edilen sanatçıya göre öneri
        mvc.perform(post("/api/follows").session(other).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).content("{\"deezerArtistId\":27}"))
                .andExpect(status().isCreated());
        mvc.perform(get("/api/playlists/recommended").session(other))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Yeni Ad"));

        // Paylaşım sayfası (Thymeleaf) giriş gerektirmez
        mvc.perform(get("/share/playlists/" + id))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Harder Better Faster Stronger")));

        // Normal kullanıcı yönetici paneline giremez
        mvc.perform(get("/admin").session(other)).andExpect(status().isForbidden());

        // DELETE (sahibi)
        mvc.perform(delete("/api/playlists/" + id).session(owner).with(csrf()))
                .andExpect(status().isNoContent());
        mvc.perform(get("/api/playlists/" + id).session(owner)).andExpect(status().isNotFound());
    }

    @Test
    void requestWithoutCsrfTokenIsRejected() throws Exception {
        MockHttpSession s = register("ali");
        mvc.perform(post("/api/playlists").session(s).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"x\",\"publicList\":true}"))
                .andExpect(status().isForbidden());
    }
}

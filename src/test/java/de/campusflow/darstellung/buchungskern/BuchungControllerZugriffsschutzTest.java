package de.campusflow.darstellung.buchungskern;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import de.campusflow.darstellung.gemeinsam.AktuellerNutzerAufloeser;
import de.campusflow.fachlogik.buchungskern.BuchungService;
import de.campusflow.fachlogik.zugangskontrolle.AuthService;
import de.campusflow.fachlogik.zugangskontrolle.Nutzer;
import de.campusflow.fachlogik.zugangskontrolle.Rolle;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

/** SP-28 / SP-40: Buchungs-API nur fuer angemeldete Nutzer (sonst 401, keine Daten). */
@WebMvcTest(BuchungController.class)
@Import(AktuellerNutzerAufloeser.class)
class BuchungControllerZugriffsschutzTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private BuchungService buchungService;

    @MockBean
    private AuthService authService;

    @Test
    void buchungslisteOhneAnmeldungLiefert401() throws Exception {
        mockMvc.perform(get("/api/v1/buchungen")).andExpect(status().isUnauthorized());
        verify(buchungService, never()).getAlleBuchungen();
    }

    @Test
    void meineBuchungenOhneAnmeldungLiefert401() throws Exception {
        mockMvc.perform(get("/api/v1/buchungen/meine")).andExpect(status().isUnauthorized());
    }

    @Test
    void einzelneBuchungOhneAnmeldungLiefert401() throws Exception {
        mockMvc.perform(get("/api/v1/buchungen/b-1")).andExpect(status().isUnauthorized());
        verify(buchungService, never()).getBuchung(any());
    }

    @Test
    void schreibzugriffeOhneAnmeldungLiefern401() throws Exception {
        String json = "{\"raumId\":\"room-101\",\"von\":\"2027-02-01T08:00:00Z\",\"bis\":\"2027-02-01T09:00:00Z\",\"zweck\":\"Test\"}";
        mockMvc.perform(post("/api/v1/buchungen").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(patch("/api/v1/buchungen/b-1").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(delete("/api/v1/buchungen/b-1")).andExpect(status().isUnauthorized());
        verify(buchungService, never()).buchungAnlegen(any(), any());
    }

    @Test
    void ungueltigerTokenLiefert401() throws Exception {
        when(authService.nutzerFuerToken("abgelaufen")).thenReturn(Optional.empty());
        mockMvc.perform(get("/api/v1/buchungen").header("Authorization", "Bearer abgelaufen"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void buchungslisteMitAnmeldungLiefert200() throws Exception {
        Nutzer anna = new Nutzer("n-2", "stud01", "Anna", Set.of(Rolle.STUDENT));
        when(authService.nutzerFuerToken("gueltig")).thenReturn(Optional.of(anna));
        when(buchungService.getAlleBuchungen()).thenReturn(List.of());
        mockMvc.perform(get("/api/v1/buchungen").header("Authorization", "Bearer gueltig"))
                .andExpect(status().isOk());
    }
}

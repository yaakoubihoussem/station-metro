package fr.iot.stationmeteo;

import fr.iot.stationmeteo.config.SecurityConfig;
import fr.iot.stationmeteo.repository.CapteurRepository;
import fr.iot.stationmeteo.repository.EmplacementRepository;
import fr.iot.stationmeteo.repository.MesureRepository;
import fr.iot.stationmeteo.web.CapteurController;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrlPattern;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@WebMvcTest(CapteurController.class)
@Import(SecurityConfig.class)
class CapteurControllerTest {

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private CapteurRepository capteurRepository;
    @MockitoBean
    private EmplacementRepository emplacementRepository;
    @MockitoBean
    private MesureRepository mesureRepository;

    @Test
    @WithMockUser(roles = "ADMIN")
    void unFormulaireVideAfficheLesErreursEtNEnregistreRien() throws Exception {
        mvc.perform(post("/capteurs/nouveau").with(csrf()).param("id", "").param("nom", "").param("type", ""))
                .andExpect(view().name("capteurs/formulaire"))
                .andExpect(model().attributeHasFieldErrors("capteur", "id", "nom", "type", "emplacement"));
        verify(capteurRepository, never()).save(any());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void unIdentifiantDejaUtiliseEstRefuse() throws Exception {
        when(capteurRepository.existsById("C01")).thenReturn(true);
        mvc.perform(post("/capteurs/nouveau").with(csrf()).param("id", "C01").param("nom", "Serre").param("type", "Temp/Hum"))
                .andExpect(model().attributeHasFieldErrorCode("capteur", "id", "duplique"));
        verify(capteurRepository, never()).save(any());
    }

    @Test
    void unVisiteurNonConnecteEstRedirigeVersLaConnexion() throws Exception {
        mvc.perform(get("/capteurs"))
                .andExpect(redirectedUrlPattern("**/login"));
    }

    @Test
    @WithMockUser(roles = "USER")
    void unOperateurPeutConsulterMaisPasSupprimer() throws Exception {
        mvc.perform(get("/capteurs")).andExpect(status().isOk());
        mvc.perform(post("/capteurs/C01/supprimer").with(csrf())).andExpect(status().isForbidden());
        verify(capteurRepository, never()).deleteById(any());
    }
}

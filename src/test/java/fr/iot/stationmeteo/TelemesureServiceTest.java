package fr.iot.stationmeteo;

import fr.iot.stationmeteo.model.Capteur;
import fr.iot.stationmeteo.model.Mesure;
import fr.iot.stationmeteo.mqtt.ConsoleMqtt;
import fr.iot.stationmeteo.mqtt.TelemesureService;
import fr.iot.stationmeteo.repository.CapteurRepository;
import fr.iot.stationmeteo.repository.MesureRepository;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.messaging.simp.SimpMessagingTemplate;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class TelemesureServiceTest {

    private final CapteurRepository capteurRepository = mock(CapteurRepository.class);
    private final MesureRepository mesureRepository = mock(MesureRepository.class);
    private final ConsoleMqtt console = new ConsoleMqtt();
    private final TelemesureService service = new TelemesureService(
            capteurRepository, mesureRepository, console, mock(SimpMessagingTemplate.class));

    @Test
    void uneTrameValideEstEnregistreeEnBase() {
        Capteur capteur = new Capteur();
        capteur.setId("C01");
        when(capteurRepository.findById("C01")).thenReturn(Optional.of(capteur));
        when(mesureRepository.save(any())).thenAnswer(i -> i.getArgument(0));

        service.traiter("meteo/capteur/C01/data", "{\"sensorId\":\"C01\",\"temperature\":22.5,\"humidity\":65}");

        ArgumentCaptor<Mesure> mesure = ArgumentCaptor.forClass(Mesure.class);
        verify(mesureRepository).save(mesure.capture());
        assertThat(mesure.getValue().getTemperature()).isEqualTo(22.5);
        assertThat(mesure.getValue().getHumidite()).isEqualTo(65.0);
        assertThat(console.lignes()).hasSize(1);
    }

    @Test
    void uneTramePourUnCapteurInconnuEstIgnoree() {
        when(capteurRepository.findById("C99")).thenReturn(Optional.empty());

        service.traiter("meteo/capteur/C99/data", "{\"sensorId\":\"C99\",\"temperature\":20,\"humidity\":50}");

        verify(mesureRepository, never()).save(any());
    }
}

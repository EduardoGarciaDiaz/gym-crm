package com.epam.gym_crm.controllers;

import com.epam.gym_crm.dtos.CreateUserResponseDTO;
import com.epam.gym_crm.dtos.Credentials;
import com.epam.gym_crm.dtos.TraineeDTO;
import com.epam.gym_crm.dtos.TraineeProfileResponse;
import com.epam.gym_crm.dtos.UpdateTraineeRequest;
import com.epam.gym_crm.entities.Trainee;
import com.epam.gym_crm.entities.Trainer;
import com.epam.gym_crm.facade.GymFacade;
import com.epam.gym_crm.mappers.ProfileMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TraineeControllerTest {

    @Mock
    private GymFacade facade;

    private TraineeController controller;
    private final Credentials auth = new Credentials("John.Smith", "pw");

    @BeforeEach
    void setUp() {
        controller = new TraineeController();
        controller.setGymFacade(facade);
        controller.setProfileMapper(new ProfileMapper());
    }

    private Trainee trainee() {
        Trainee t = new Trainee();
        t.setFirstName("John");
        t.setLastName("Smith");
        t.setUsername("John.Smith");
        t.setPassword("pw");
        t.setIsActive(true);
        return t;
    }

    @Test
    void createTrainee_returns201WithGeneratedCredentials() {
        TraineeDTO dto = new TraineeDTO("John", "Smith", null, null);
        when(facade.createTrainee(dto)).thenReturn(new CreateUserResponseDTO("John.Smith", "abc"));

        ResponseEntity<CreateUserResponseDTO> response = controller.createTrainee(dto);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(response.getBody()).isEqualTo(new CreateUserResponseDTO("John.Smith", "abc"));
    }

    @Test
    void getTrainee_existing_returns200WithProfileAndTrainers() {
        Trainer trainer = new Trainer();
        trainer.setUsername("Ana.Torres");
        when(facade.getTrainee(auth, "John.Smith")).thenReturn(Optional.of(trainee()));
        when(facade.getTraineeTrainers(auth, "John.Smith")).thenReturn(List.of(trainer));

        ResponseEntity<TraineeProfileResponse> response = controller.getTrainee(auth, "John.Smith");

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody().username()).isEqualTo("John.Smith");
        assertThat(response.getBody().trainers()).extracting("username").containsExactly("Ana.Torres");
    }

    @Test
    void getTrainee_unknown_throwsNoSuchElement() {
        when(facade.getTrainee(auth, "No.Existe")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> controller.getTrainee(auth, "No.Existe"))
                .isInstanceOf(NoSuchElementException.class);
    }

    @Test
    void updateTrainee_returns200WithUpdatedProfile() {
        UpdateTraineeRequest request = new UpdateTraineeRequest("John", "Smith", null, null, true);
        when(facade.updateTrainee(auth, "John.Smith", request)).thenReturn(trainee());
        when(facade.getTraineeTrainers(auth, "John.Smith")).thenReturn(List.of());

        ResponseEntity<TraineeProfileResponse> response = controller.updateTrainee(auth, "John.Smith", request);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody().firstName()).isEqualTo("John");
        assertThat(response.getBody().trainers()).isEmpty();
    }

    @Test
    void deleteTrainee_deleted_returns200() {
        when(facade.deleteTrainee(auth, "John.Smith")).thenReturn(true);

        assertThat(controller.deleteTrainee(auth, "John.Smith").getStatusCode()).isEqualTo(HttpStatus.OK);
    }

    @Test
    void deleteTrainee_nothingDeleted_throwsNoSuchElement() {
        when(facade.deleteTrainee(auth, "John.Smith")).thenReturn(false);

        assertThatThrownBy(() -> controller.deleteTrainee(auth, "John.Smith"))
                .isInstanceOf(NoSuchElementException.class);
    }
}

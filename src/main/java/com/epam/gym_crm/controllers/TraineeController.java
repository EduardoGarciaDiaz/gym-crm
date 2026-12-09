package com.epam.gym_crm.controllers;

import com.epam.gym_crm.dtos.CreateUserResponseDTO;
import com.epam.gym_crm.dtos.Credentials;
import com.epam.gym_crm.dtos.TraineeDTO;
import com.epam.gym_crm.dtos.TraineeProfileResponse;
import com.epam.gym_crm.dtos.UpdateTraineeRequest;
import com.epam.gym_crm.entities.Trainee;
import com.epam.gym_crm.facade.GymFacade;
import com.epam.gym_crm.mappers.ProfileMapper;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.NoSuchElementException;

@RestController
@RequestMapping("/api/v1/trainees")
public class TraineeController {

    private GymFacade gymFacade;
    private ProfileMapper profileMapper;

    @Autowired
    public void setGymFacade(GymFacade gymFacade) {
        this.gymFacade = gymFacade;
    }

    @Autowired
    public void setProfileMapper(ProfileMapper profileMapper) {
        this.profileMapper = profileMapper;
    }

    @PostMapping
    public ResponseEntity<CreateUserResponseDTO> createTrainee(@RequestBody @Valid TraineeDTO traineeDTO) {
        return ResponseEntity.status(HttpStatus.CREATED).body(gymFacade.createTrainee(traineeDTO));
    }

    @GetMapping("/{username}")
    public ResponseEntity<TraineeProfileResponse> getTrainee(Credentials auth, @PathVariable String username) {
        Trainee trainee = gymFacade.getTrainee(auth, username)
                .orElseThrow(() -> new NoSuchElementException("Trainee not found: " + username));
        return ResponseEntity.ok(profileMapper.toTraineeProfile(trainee, gymFacade.getTraineeTrainers(auth, username)));
    }

    @PutMapping("/{username}")
    public ResponseEntity<TraineeProfileResponse> updateTrainee(Credentials auth,
                                                                @PathVariable String username,
                                                                @RequestBody @Valid UpdateTraineeRequest request) {
        Trainee updated = gymFacade.updateTrainee(auth, username, request);
        return ResponseEntity.ok(profileMapper.toTraineeProfile(updated, gymFacade.getTraineeTrainers(auth, username)));
    }

    @DeleteMapping("/{username}")
    public ResponseEntity<Void> deleteTrainee(Credentials auth, @PathVariable String username) {
        if (!gymFacade.deleteTrainee(auth, username)) {
            throw new NoSuchElementException("Trainee not found: " + username);
        }
        return ResponseEntity.ok().build();
    }
}

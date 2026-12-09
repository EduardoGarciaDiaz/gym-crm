package com.epam.gym_crm.controllers;

import com.epam.gym_crm.dtos.CreateUserResponseDTO;
import com.epam.gym_crm.dtos.Credentials;
import com.epam.gym_crm.dtos.TrainerDTO;
import com.epam.gym_crm.dtos.TrainerProfileResponse;
import com.epam.gym_crm.dtos.UpdateTrainerRequest;
import com.epam.gym_crm.entities.Trainer;
import com.epam.gym_crm.facade.GymFacade;
import com.epam.gym_crm.mappers.ProfileMapper;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.NoSuchElementException;

@RestController
@RequestMapping("/api/v1/trainers")
public class TrainerController {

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
    public ResponseEntity<CreateUserResponseDTO> createTrainer(@RequestBody @Valid TrainerDTO trainerDTO) {
        return ResponseEntity.status(HttpStatus.CREATED).body(gymFacade.createTrainer(trainerDTO));
    }

    @GetMapping("/{username}")
    public ResponseEntity<TrainerProfileResponse> getTrainer(Credentials auth, @PathVariable String username) {
        Trainer trainer = gymFacade.getTrainer(auth, username)
                .orElseThrow(() -> new NoSuchElementException("Trainer not found: " + username));
        return ResponseEntity.ok(profileMapper.toTrainerProfile(trainer, gymFacade.getTrainerTrainees(auth, username)));
    }

    @PutMapping("/{username}")
    public ResponseEntity<TrainerProfileResponse> updateTrainer(Credentials auth,
                                                                @PathVariable String username,
                                                                @RequestBody @Valid UpdateTrainerRequest request) {
        Trainer updated = gymFacade.updateTrainer(auth, username, request);
        return ResponseEntity.ok(profileMapper.toTrainerProfile(updated, gymFacade.getTrainerTrainees(auth, username)));
    }
}

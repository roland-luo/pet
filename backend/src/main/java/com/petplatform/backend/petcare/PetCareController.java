package com.petplatform.backend.petcare;

import com.petplatform.backend.common.ApiResponse;
import com.petplatform.backend.common.Dtos;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class PetCareController {
    private final PetCareService petCare;

    public PetCareController(PetCareService petCare) {
        this.petCare = petCare;
    }

    @GetMapping("/pets")
    public ApiResponse<List<Dtos.PetProfileResponse>> pets() {
        return ApiResponse.ok(petCare.pets());
    }

    @PostMapping("/pets")
    public ApiResponse<Dtos.PetProfileResponse> createPet(@Valid @RequestBody Dtos.PetProfileRequest request) {
        return ApiResponse.ok(petCare.createPet(request));
    }

    @PutMapping("/pets/{id}")
    public ApiResponse<Dtos.PetProfileResponse> updatePet(@PathVariable Long id, @Valid @RequestBody Dtos.PetProfileRequest request) {
        return ApiResponse.ok(petCare.updatePet(id, request));
    }

    @DeleteMapping("/pets/{id}")
    public ApiResponse<Void> deletePet(@PathVariable Long id) {
        petCare.deletePet(id);
        return ApiResponse.ok();
    }

    @GetMapping("/reminders")
    public ApiResponse<List<Dtos.PetReminderResponse>> reminders() {
        return ApiResponse.ok(petCare.reminders());
    }

    @GetMapping("/reminders/upcoming")
    public ApiResponse<List<Dtos.PetReminderResponse>> upcomingReminders(@RequestParam(defaultValue = "3") int limit) {
        return ApiResponse.ok(petCare.upcomingReminders(limit));
    }

    @PostMapping("/reminders")
    public ApiResponse<Dtos.PetReminderResponse> createReminder(@Valid @RequestBody Dtos.PetReminderRequest request) {
        return ApiResponse.ok(petCare.createReminder(request));
    }

    @PutMapping("/reminders/{id}")
    public ApiResponse<Dtos.PetReminderResponse> updateReminder(@PathVariable Long id, @Valid @RequestBody Dtos.PetReminderRequest request) {
        return ApiResponse.ok(petCare.updateReminder(id, request));
    }

    @PostMapping("/reminders/{id}/toggle")
    public ApiResponse<Dtos.PetReminderResponse> toggleReminderDone(@PathVariable Long id) {
        return ApiResponse.ok(petCare.toggleReminderDone(id));
    }

    @DeleteMapping("/reminders/{id}")
    public ApiResponse<Void> deleteReminder(@PathVariable Long id) {
        petCare.deleteReminder(id);
        return ApiResponse.ok();
    }
}

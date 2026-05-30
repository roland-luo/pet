package com.petplatform.backend.petcare;

import com.petplatform.backend.common.*;
import com.petplatform.backend.entity.PetProfileEntity;
import com.petplatform.backend.entity.PetReminderEntity;
import com.petplatform.backend.repository.PetProfileRepository;
import com.petplatform.backend.repository.PetReminderRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class PetCareService {
    private final PetProfileRepository pets;
    private final PetReminderRepository reminders;

    public PetCareService(PetProfileRepository pets, PetReminderRepository reminders) {
        this.pets = pets;
        this.reminders = reminders;
    }

    public List<Dtos.PetProfileResponse> pets() {
        return pets.findByUserIdOrderByCreatedAtDesc(Defaults.DEFAULT_USER_ID).stream()
                .map(this::toPetResponse)
                .toList();
    }

    @Transactional
    public Dtos.PetProfileResponse createPet(Dtos.PetProfileRequest request) {
        var pet = new PetProfileEntity();
        pet.userId = Defaults.DEFAULT_USER_ID;
        pet.createdAt = LocalDateTime.now();
        applyPetRequest(pet, request);
        pets.save(pet);
        return toPetResponse(pet);
    }

    @Transactional
    public Dtos.PetProfileResponse updatePet(Long id, Dtos.PetProfileRequest request) {
        var pet = requirePet(id);
        applyPetRequest(pet, request);
        return toPetResponse(pet);
    }

    @Transactional
    public void deletePet(Long id) {
        var pet = requirePet(id);
        reminders.deleteByPetId(pet.id);
        pets.delete(pet);
    }

    public List<Dtos.PetReminderResponse> reminders() {
        return reminders.findByUserIdOrderByDoneAscDateAsc(Defaults.DEFAULT_USER_ID).stream()
                .map(this::toReminderResponse)
                .toList();
    }

    public List<Dtos.PetReminderResponse> upcomingReminders(int limit) {
        return reminders.findByUserIdOrderByDoneAscDateAsc(Defaults.DEFAULT_USER_ID).stream()
                .filter(reminder -> !reminder.done)
                .limit(Math.max(1, Math.min(limit, 20)))
                .map(this::toReminderResponse)
                .toList();
    }

    @Transactional
    public Dtos.PetReminderResponse createReminder(Dtos.PetReminderRequest request) {
        requirePet(request.petId());
        var reminder = new PetReminderEntity();
        reminder.userId = Defaults.DEFAULT_USER_ID;
        reminder.createdAt = LocalDateTime.now();
        applyReminderRequest(reminder, request);
        reminders.save(reminder);
        return toReminderResponse(reminder);
    }

    @Transactional
    public Dtos.PetReminderResponse updateReminder(Long id, Dtos.PetReminderRequest request) {
        var reminder = requireReminder(id);
        requirePet(request.petId());
        applyReminderRequest(reminder, request);
        return toReminderResponse(reminder);
    }

    @Transactional
    public Dtos.PetReminderResponse toggleReminderDone(Long id) {
        var reminder = requireReminder(id);
        reminder.done = !reminder.done;
        return toReminderResponse(reminder);
    }

    @Transactional
    public void deleteReminder(Long id) {
        reminders.delete(requireReminder(id));
    }

    private void applyPetRequest(PetProfileEntity pet, Dtos.PetProfileRequest request) {
        pet.name = request.name();
        pet.species = request.species();
        pet.breed = safe(request.breed());
        pet.birthday = parseOptionalDate(request.birthday(), "生日日期格式不正确");
        pet.weight = safe(request.weight());
        pet.vaccine = safe(request.vaccine());
        pet.deworm = safe(request.deworm());
        pet.allergies = safe(request.allergies());
        pet.avatar = request.avatar();
    }

    private void applyReminderRequest(PetReminderEntity reminder, Dtos.PetReminderRequest request) {
        reminder.petId = request.petId();
        reminder.type = request.type();
        reminder.title = request.title();
        reminder.date = parseRequiredDate(request.date(), "提醒日期格式不正确");
        reminder.note = safe(request.note());
        reminder.done = request.done() != null && request.done();
    }

    private Dtos.PetProfileResponse toPetResponse(PetProfileEntity pet) {
        return new Dtos.PetProfileResponse(
                String.valueOf(pet.id),
                pet.name,
                pet.species,
                pet.breed,
                pet.birthday == null ? "" : pet.birthday.toString(),
                pet.weight,
                pet.vaccine,
                pet.deworm,
                pet.allergies,
                pet.avatar,
                pet.createdAt.toString()
        );
    }

    private Dtos.PetReminderResponse toReminderResponse(PetReminderEntity reminder) {
        return new Dtos.PetReminderResponse(
                String.valueOf(reminder.id),
                String.valueOf(reminder.petId),
                reminder.type,
                reminder.title,
                reminder.date.toString(),
                reminder.note,
                reminder.done,
                reminder.createdAt.toString()
        );
    }

    private PetProfileEntity requirePet(Long id) {
        var pet = pets.findById(id).orElseThrow(() -> BusinessException.notFound("宠物档案不存在"));
        if (!Defaults.DEFAULT_USER_ID.equals(pet.userId)) {
            throw BusinessException.badRequest("只能操作自己的宠物档案");
        }
        return pet;
    }

    private PetReminderEntity requireReminder(Long id) {
        var reminder = reminders.findById(id).orElseThrow(() -> BusinessException.notFound("提醒不存在"));
        if (!Defaults.DEFAULT_USER_ID.equals(reminder.userId)) {
            throw BusinessException.badRequest("只能操作自己的提醒");
        }
        return reminder;
    }

    private String safe(String value) {
        return value == null ? "" : value.trim();
    }

    private LocalDate parseOptionalDate(String value, String message) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return parseRequiredDate(value, message);
    }

    private LocalDate parseRequiredDate(String value, String message) {
        try {
            return LocalDate.parse(value);
        } catch (RuntimeException exception) {
            throw BusinessException.badRequest(message);
        }
    }
}

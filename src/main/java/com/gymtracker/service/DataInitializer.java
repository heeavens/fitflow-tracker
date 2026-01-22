package com.gymtracker.service;

import com.gymtracker.model.entity.Exercise;
import com.gymtracker.model.enums.Equipment;
import com.gymtracker.model.enums.MuscleGroup;
import com.gymtracker.repository.ExerciseRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class DataInitializer implements CommandLineRunner {

    private final ExerciseRepository exerciseRepository;

    public DataInitializer(ExerciseRepository exerciseRepository) {
        this.exerciseRepository = exerciseRepository;
    }

    @Override
    public void run(String... args) {
        if (exerciseRepository.findByUserIsNull().isEmpty()) {
            initializeExercises();
        }
    }

    private void initializeExercises() {
        List<Exercise> exercises = List.of(
                new Exercise("Жим лёжа", MuscleGroup.CHEST, Equipment.BARBELL, false, null),
                new Exercise("Жим гантелей лёжа", MuscleGroup.CHEST, Equipment.DUMBBELL, false, null),
                new Exercise("Отжимания на брусьях", MuscleGroup.CHEST, Equipment.BODYWEIGHT, false, null),
                new Exercise("Разводка гантелей", MuscleGroup.CHEST, Equipment.DUMBBELL, false, null),
                new Exercise("Жим в тренажере", MuscleGroup.CHEST, Equipment.MACHINE, false, null),

                new Exercise("Подтягивания", MuscleGroup.BACK, Equipment.BODYWEIGHT, false, null),
                new Exercise("Тяга штанги в наклоне", MuscleGroup.BACK, Equipment.BARBELL, false, null),
                new Exercise("Тяга верхнего блока", MuscleGroup.BACK, Equipment.CABLE, false, null),
                new Exercise("Тяга гантели в наклоне", MuscleGroup.BACK, Equipment.DUMBBELL, false, null),
                new Exercise("Тяга нижнего блока", MuscleGroup.BACK, Equipment.CABLE, false, null),

                new Exercise("Приседания со штангой", MuscleGroup.LEGS, Equipment.BARBELL, false, null),
                new Exercise("Жим ногами", MuscleGroup.LEGS, Equipment.MACHINE, false, null),
                new Exercise("Выпады", MuscleGroup.LEGS, Equipment.DUMBBELL, false, null),
                new Exercise("Разгибание ног", MuscleGroup.LEGS, Equipment.MACHINE, false, null),
                new Exercise("Сгибание ног", MuscleGroup.LEGS, Equipment.MACHINE, false, null),
                new Exercise("Становая тяга", MuscleGroup.LEGS, Equipment.BARBELL, false, null),

                new Exercise("Жим стоя", MuscleGroup.SHOULDERS, Equipment.BARBELL, false, null),
                new Exercise("Жим гантелей сидя", MuscleGroup.SHOULDERS, Equipment.DUMBBELL, false, null),
                new Exercise("Махи гантелями в стороны", MuscleGroup.SHOULDERS, Equipment.DUMBBELL, false, null),
                new Exercise("Тяга к подбородку", MuscleGroup.SHOULDERS, Equipment.BARBELL, false, null),
                new Exercise("Махи в наклоне", MuscleGroup.SHOULDERS, Equipment.DUMBBELL, false, null),

                new Exercise("Подъём штанги на бицепс", MuscleGroup.ARMS, Equipment.BARBELL, false, null),
                new Exercise("Подъём гантелей на бицепс", MuscleGroup.ARMS, Equipment.DUMBBELL, false, null),
                new Exercise("Молотки", MuscleGroup.ARMS, Equipment.DUMBBELL, false, null),
                new Exercise("Французский жим", MuscleGroup.ARMS, Equipment.BARBELL, false, null),
                new Exercise("Разгибание на блоке", MuscleGroup.ARMS, Equipment.CABLE, false, null),
                new Exercise("Отжимания узким хватом", MuscleGroup.ARMS, Equipment.BODYWEIGHT, false, null),

                new Exercise("Планка", MuscleGroup.CORE, Equipment.BODYWEIGHT, false, null),
                new Exercise("Скручивания", MuscleGroup.CORE, Equipment.BODYWEIGHT, false, null),
                new Exercise("Подъём ног в висе", MuscleGroup.CORE, Equipment.BODYWEIGHT, false, null),

                new Exercise("Бег на дорожке", MuscleGroup.CARDIO, Equipment.MACHINE, false, null),
                new Exercise("Велотренажер", MuscleGroup.CARDIO, Equipment.MACHINE, false, null),
                new Exercise("Эллипс", MuscleGroup.CARDIO, Equipment.MACHINE, false, null));

        exerciseRepository.saveAll(exercises);
    }
}

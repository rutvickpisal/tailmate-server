package com.pcodes.tailmate.pet;

import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/pets")
public class PetController {

    @Autowired
    private PetRepository petRepository;

    @GetMapping("/getAll")
    public List<Pet> getAllPets() {
        List<Pet> pets = petRepository.findAll();
        System.out.println("PETS" + pets.get(1).toString());
        return pets;
    }

    @PostMapping("/addPet")
    public Pet createPet(@Valid @RequestBody Pet pet) {
        return petRepository.save(pet);
    }
}

package com.example.demo.services;

import com.example.demo.config.RabbitMQConfig;
import com.example.demo.dtos.PersonDTO;
import com.example.demo.dtos.PersonDetailsDTO;
import com.example.demo.dtos.builders.PersonBuilder;
import com.example.demo.entities.Person;
import com.example.demo.handlers.exceptions.model.ResourceNotFoundException;
import com.example.demo.repositories.PersonRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 📋 PersonService - Serviciul pentru gestionarea profilurilor (USER SERVICE)
 *
 * responsabilitati:
 * - CRUD operations pentru Person (profile: name, address, age)
 * - NU publică USER_ADDED/USER_UPDATED (Auth Service e responsabil)
 * - Publică doar USER_DELETED (dacă e cazul)
 *
 * IMPORTANT:
 * - User Service stochează doar profile-uri (name, address, age)
 * - Auth Service e sursa de adevăr pentru userId, username, role, password
 * - Sincronizarea se face prin WebClient (Auth → User) + RabbitMQ (backup)
 */
@Service
public class PersonService {
    private static final Logger LOGGER = LoggerFactory.getLogger(PersonService.class);

    private final PersonRepository personRepository;
    private final RabbitTemplate rabbitTemplate;

    @Autowired
    public PersonService(PersonRepository personRepository, RabbitTemplate rabbitTemplate) {
        this.personRepository = personRepository;
        this.rabbitTemplate = rabbitTemplate;
    }

    public List<PersonDTO> findPersons() {
        List<Person> personList = personRepository.findAll();

        return personList.stream()
                .map(PersonBuilder::toPersonDTO)
                .collect(Collectors.toList());
    }

    /**
     * User Service NU publica USER_ADDED/USER_UPDATED
     * Auth Service e responsabil pentru aceste evenimente
     * ac metodă e fol doar pentru USER_DELETED (dacă e cazul)
     */
    private void publishUserSync(String eventType, Person person) {
        try {
            Map<String, Object> event = new HashMap<>();
            event.put("eventType", eventType);
            event.put("id", person.getId().toString());
            event.put("name", person.getName());
            event.put("address", person.getAddress());
            event.put("age", person.getAge());

            // Publică la exchange-ul fanout
            rabbitTemplate.convertAndSend(RabbitMQConfig.SYNC_EXCHANGE, "", event);

            LOGGER.info("📤 Published user sync: {} for user {}", eventType, person.getId());
        } catch (Exception e) {
            LOGGER.error("❌ Failed to publish user sync event", e);
        }
    }

    public PersonDetailsDTO findPersonById(UUID id) {
        Optional<Person> prosumerOptional = personRepository.findById(id);

        if (!prosumerOptional.isPresent()) {
            LOGGER.error("Person with id {} was not found in db", id);
            throw new ResourceNotFoundException(Person.class.getSimpleName() + " with id: " + id);
        }

        return PersonBuilder.toPersonDetailsDTO(prosumerOptional.get());
    }

    /**
     * METODA NU TREBUIE APELATA DIN EXTERIOR
     */
    public UUID insert(PersonDetailsDTO personDTO) {
        Person person = PersonBuilder.toEntity(personDTO);

        person = personRepository.save(person);

        LOGGER.debug("Person with id {} was inserted in db", person.getId());

        // NU publicam USER_ADDED aici - Auth Service e responsabil
        // publishUserSync("USER_ADDED", person);

        return person.getId();
    }

    public void delete(UUID id) {
        Person person = personRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(Person.class.getSimpleName() + " with id: " + id));

        // Ștergem Person din user-db
        personRepository.delete(person);

        LOGGER.debug("Person with id {} was deleted from db", id);

         publishUserSync("USER_DELETED", person);
    }


    public UUID update(UUID id, PersonDetailsDTO personDTO) {
        Person existingPerson = personRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(Person.class.getSimpleName() + " with id: " + id));

        existingPerson.setName(personDTO.getName());
        existingPerson.setAge(personDTO.getAge());
        existingPerson.setAddress(personDTO.getAddress());

        Person updatedPerson = personRepository.save(existingPerson);
        LOGGER.debug("Person with id {} was updated in db", id);


        return updatedPerson.getId();
    }

    // met pt UserInternalController
    public void save(Person person) {
        personRepository.save(person);
        LOGGER.debug("Saved person with id {}", person.getId());
    }

    public boolean existsById(UUID id) {
        return personRepository.existsById(id);
    }

    public void deleteById(UUID id) {
        personRepository.deleteById(id);
        LOGGER.debug("Deleted person with id {}", id);
    }

    public List<Person> findAllPersonEntities() {
        return personRepository.findAll();
    }

    public Optional<Person> findById(UUID id) {
        return personRepository.findById(id);
    }
}
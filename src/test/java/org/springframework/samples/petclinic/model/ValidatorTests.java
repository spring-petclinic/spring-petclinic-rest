package org.springframework.samples.petclinic.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;

/**
 * @author Michael Isvy
 *         Simple test to make sure that Bean Validation is working
 *         (useful when upgrading to a new version of Hibernate Validator/ Bean Validation)
 */
class ValidatorTests {

    private Validator createValidator() {
        LocalValidatorFactoryBean localValidatorFactoryBean = new LocalValidatorFactoryBean();
        localValidatorFactoryBean.afterPropertiesSet();
        return localValidatorFactoryBean;
    }

    @Test
    void shouldNotValidateWhenFirstNameEmpty() {

        LocaleContextHolder.setLocale(Locale.ENGLISH);
        Person person = new Person();
        person.setFirstName("");
        person.setLastName("smith");

        Validator validator = createValidator();
        Set<ConstraintViolation<Person>> constraintViolations = validator.validate(person);

        assertThat(constraintViolations.size()).isEqualTo(1);
        ConstraintViolation<Person> violation = constraintViolations.iterator().next();
        assertThat(violation.getPropertyPath().toString()).isEqualTo("firstName");
        assertThat(violation.getMessage()).isEqualTo("must not be blank");
    }

    @Test
    void shouldNotValidateWhenPetBirthDateNull() {

        LocaleContextHolder.setLocale(Locale.ENGLISH);
        Pet pet = new Pet();
        pet.setName("Leo");

        Validator validator = createValidator();
        Set<ConstraintViolation<Pet>> constraintViolations = validator.validate(pet);

        assertThat(constraintViolations.size()).isEqualTo(1);
        ConstraintViolation<Pet> violation = constraintViolations.iterator().next();
        assertThat(violation.getPropertyPath().toString()).isEqualTo("birthDate");
        assertThat(violation.getMessage()).isEqualTo("must not be null");
    }

    @Test
    void shouldNotValidateWhenFirstNameContainsOnlySpaces() {
        Person person = new Person();
        person.setFirstName("   ");
        person.setLastName("smith");

        Validator validator = createValidator();
        Set<ConstraintViolation<Person>> violations = validator.validate(person);

        assertThat(violations).hasSize(1);
        assertThat(violations.iterator().next().getPropertyPath().toString())
            .isEqualTo("firstName");
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   ", "\t\n"})
    void shouldRejectBlankNames(String value) {
        Validator validator = createValidator();

        assertThat(validator.validateValue(NamedEntity.class, "name", value)).isNotEmpty();
        assertThat(validator.validateValue(Person.class, "firstName", value)).isNotEmpty();
        assertThat(validator.validateValue(Person.class, "lastName", value)).isNotEmpty();
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   ", "\t\n"})
    void shouldRejectBlankOwnerDetails(String value) {
        Validator validator = createValidator();

        assertThat(validator.validateValue(Owner.class, "address", value)).isNotEmpty();
        assertThat(validator.validateValue(Owner.class, "city", value)).isNotEmpty();
        assertThat(validator.validateValue(Owner.class, "telephone", value)).isNotEmpty();
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   ", "\t\n"})
    void shouldRejectBlankVisitDescription(String value) {
        Validator validator = createValidator();

        assertThat(validator.validateValue(Visit.class, "description", value)).isNotEmpty();
    }

    @ParameterizedTest
    @ValueSource(strings = {"123456789", "12345678901", "12345abcde", "+123456789"})
    void shouldRejectInvalidTelephone(String value) {
        Validator validator = createValidator();

        assertThat(validator.validateValue(Owner.class, "telephone", value)).isNotEmpty();
    }

    @Test
    void shouldAcceptValidDetails() {
        Validator validator = createValidator();

        assertThat(validator.validateValue(NamedEntity.class, "name", "Leo")).isEmpty();
        assertThat(validator.validateValue(Person.class, "firstName", "John")).isEmpty();
        assertThat(validator.validateValue(Person.class, "lastName", "Smith")).isEmpty();
        assertThat(validator.validateValue(Owner.class, "address", "10 Main Street")).isEmpty();
        assertThat(validator.validateValue(Owner.class, "city", "New Delhi")).isEmpty();
        assertThat(validator.validateValue(Owner.class, "telephone", "0123456789")).isEmpty();
        assertThat(validator.validateValue(Visit.class, "description", "Annual checkup")).isEmpty();
    }

    @Test
    void shouldNotValidateWhenVisitDateNull() {

        LocaleContextHolder.setLocale(Locale.ENGLISH);
        Visit visit = new Visit();
        visit.setDescription("rabies shot");

        Validator validator = createValidator();
        Set<ConstraintViolation<Visit>> constraintViolations = validator.validate(visit);

        assertThat(constraintViolations.size()).isEqualTo(1);
        ConstraintViolation<Visit> violation = constraintViolations.iterator().next();
        assertThat(violation.getPropertyPath().toString()).isEqualTo("date");
        assertThat(violation.getMessage()).isEqualTo("must not be null");
    }

    @Test
    void shouldNotValidateWhenTelephoneHasWrongLength() {
        LocaleContextHolder.setLocale(Locale.ENGLISH);
        Owner owner = new Owner();
        owner.setFirstName("John");
        owner.setLastName("Smith");
        owner.setAddress("10 Main Street");
        owner.setCity("Madison");
        owner.setTelephone("12345");

        Set<ConstraintViolation<Owner>> violations = createValidator().validate(owner);

        assertThat(violations).hasSize(1);
        ConstraintViolation<Owner> violation = violations.iterator().next();
        assertThat(violation.getPropertyPath().toString()).isEqualTo("telephone");
        assertThat(violation.getMessage()).isEqualTo("Phone number must be exactly 10 digits");
    }

    @Test
    void shouldValidateCompleteOwner() {
        Owner owner = new Owner();
        owner.setFirstName("John");
        owner.setLastName("Smith");
        owner.setAddress("10 Main Street");
        owner.setCity("Madison");
        owner.setTelephone("6085551023");

        assertThat(createValidator().validate(owner)).isEmpty();
    }

    @Test
    void ownerShouldFindPetByNameIgnoringCase() {
        Owner owner = new Owner();
        Pet leo = pet(null, "Leo");
        owner.addPet(leo);

        assertThat(owner.getPet("leo")).isSameAs(leo);
        assertThat(owner.getPet("LEO")).isSameAs(leo);
        assertThat(owner.getPet("Max")).isNull();
        assertThat(leo.getOwner()).isSameAs(owner);
    }

    @Test
    void ownerShouldIgnoreNewPetsWhenRequested() {
        Owner owner = new Owner();
        Pet newPet = pet(null, "Leo");
        Pet savedPet = pet(5, "Max");
        owner.addPet(newPet);
        owner.addPet(savedPet);

        assertThat(owner.getPet("Leo", true)).isNull();
        assertThat(owner.getPet("Leo", false)).isSameAs(newPet);
        assertThat(owner.getPet("Max", true)).isSameAs(savedPet);
    }

    @Test
    void ownerShouldFindPetById() {
        Owner owner = new Owner();
        Pet leo = pet(1, "Leo");
        Pet max = pet(2, "Max");
        owner.setPets(List.of(leo, max));

        assertThat(owner.getPet(2)).isSameAs(max);
        assertThat(owner.getPet(3)).isNull();
    }

    @Test
    void ownerShouldReturnPetsSortedByNameAndUnmodifiable() {
        Owner owner = new Owner();
        owner.addPet(pet(1, "max"));
        owner.addPet(pet(2, "Basil"));
        owner.addPet(pet(3, "leo"));

        List<Pet> pets = owner.getPets();

        assertThat(pets).extracting(Pet::getName).containsExactly("Basil", "leo", "max");
        assertThatThrownBy(() -> pets.add(pet(4, "Rosy"))).isInstanceOf(UnsupportedOperationException.class);
    }

    @Test
    void ownerWithoutPetsShouldReturnEmptyList() {
        Owner owner = new Owner();

        assertThat(owner.getPets()).isEmpty();
        assertThat(owner.getPet("Leo")).isNull();
    }

    @Test
    void ownerToStringShouldContainFields() {
        Owner owner = new Owner();
        owner.setId(7);
        owner.setFirstName("George");
        owner.setLastName("Franklin");
        owner.setCity("Madison");
        owner.setAddress("110 W. Liberty St.");
        owner.setTelephone("6085551023");

        assertThat(owner.toString())
            .contains("id = 7")
            .contains("new = false")
            .contains("lastName = 'Franklin'")
            .contains("firstName = 'George'")
            .contains("city = 'Madison'")
            .contains("telephone = '6085551023'");
    }

    @Test
    void petShouldReturnVisitsSortedByDateDescending() {
        Pet pet = pet(1, "Leo");
        Visit older = visit(LocalDate.of(2013, 1, 1));
        Visit newer = visit(LocalDate.of(2014, 6, 1));
        Visit middle = visit(LocalDate.of(2013, 9, 15));
        pet.addVisit(older);
        pet.addVisit(newer);
        pet.addVisit(middle);

        List<Visit> visits = pet.getVisits();

        assertThat(visits).containsExactly(newer, middle, older);
        assertThat(older.getPet()).isSameAs(pet);
        assertThatThrownBy(() -> visits.remove(0)).isInstanceOf(UnsupportedOperationException.class);
    }

    @Test
    void petSetVisitsShouldReplaceExistingVisits() {
        Pet pet = pet(1, "Leo");
        pet.addVisit(visit(LocalDate.of(2013, 1, 1)));
        Visit replacement = visit(LocalDate.of(2020, 1, 1));

        pet.setVisits(List.of(replacement));

        assertThat(pet.getVisits()).containsExactly(replacement);
    }

    @Test
    void vetShouldManageSpecialties() {
        Vet vet = new Vet();
        assertThat(vet.getNrOfSpecialties()).isZero();
        assertThat(vet.getSpecialties()).isEmpty();

        vet.addSpecialty(specialty("surgery"));
        vet.addSpecialty(specialty("Dentistry"));
        vet.addSpecialty(specialty("radiology"));

        assertThat(vet.getNrOfSpecialties()).isEqualTo(3);
        assertThat(vet.getSpecialties()).extracting(Specialty::getName)
            .containsExactly("Dentistry", "radiology", "surgery");

        vet.clearSpecialties();
        assertThat(vet.getNrOfSpecialties()).isZero();

        vet.setSpecialties(List.of(specialty("surgery")));
        assertThat(vet.getSpecialties()).extracting(Specialty::getName).containsExactly("surgery");
    }

    @Test
    void baseEntityShouldBeNewUntilIdIsSet() {
        PetType type = new PetType();
        assertThat(type.isNew()).isTrue();
        type.setId(1);
        assertThat(type.isNew()).isFalse();
    }

    @Test
    void namedEntityToStringShouldReturnName() {
        PetType type = new PetType();
        type.setName("cat");
        assertThat(type.toString()).isEqualTo("cat");
    }

    @Test
    void userAddRoleShouldCreateRoleSet() {
        User user = new User();
        assertThat(user.getRoles()).isNull();

        user.addRole("ROLE_ADMIN");
        user.addRole("ROLE_VET_ADMIN");

        assertThat(user.getRoles()).extracting(Role::getName)
            .containsExactlyInAnyOrder("ROLE_ADMIN", "ROLE_VET_ADMIN");
        assertThat(user.getRoles()).allMatch(role -> role.getUser() == null);
    }

    private static Pet pet(Integer id, String name) {
        Pet pet = new Pet();
        pet.setId(id);
        pet.setName(name);
        return pet;
    }

    private static Visit visit(LocalDate date) {
        Visit visit = new Visit();
        visit.setDate(date);
        visit.setDescription("checkup");
        return visit;
    }

    private static Specialty specialty(String name) {
        Specialty specialty = new Specialty();
        specialty.setName(name);
        return specialty;
    }

}

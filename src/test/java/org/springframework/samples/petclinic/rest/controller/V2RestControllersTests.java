package org.springframework.samples.petclinic.rest.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.samples.petclinic.mapper.OwnerMapper;
import org.springframework.samples.petclinic.mapper.PetMapper;
import org.springframework.samples.petclinic.rest.advice.ExceptionControllerAdvice;
import org.springframework.samples.petclinic.rest.controller.v2.OwnerRestControllerV2;
import org.springframework.samples.petclinic.rest.controller.v2.PetRestControllerV2;
import org.springframework.samples.petclinic.rest.dto.OwnerDto;
import org.springframework.samples.petclinic.rest.dto.PetDto;
import org.springframework.samples.petclinic.rest.dto.PetTypeDto;
import org.springframework.samples.petclinic.service.ClinicService;
import org.springframework.samples.petclinic.service.clinicService.ApplicationTestConfig;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.web.WebAppConfiguration;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

@SpringBootTest
@ContextConfiguration(classes = ApplicationTestConfig.class)
@WebAppConfiguration
public class V2RestControllersTests {
    @Autowired
    private OwnerRestControllerV2 ownerRestControllerV2;

    @Autowired
    private PetRestControllerV2 petRestControllerV2;

    @Autowired
    private OwnerMapper ownerMapper;

    @Autowired
    private PetMapper petMapper;

    @MockitoBean
    private ClinicService clinicService;

    private MockMvc mockMvc;

    private List<OwnerDto> owners;

    private List<PetDto> pets;

    @BeforeEach
    void initOwners() {
        this.mockMvc = MockMvcBuilders.standaloneSetup(ownerRestControllerV2, petRestControllerV2)
            .setControllerAdvice(new ExceptionControllerAdvice())
            .build();
        owners = new ArrayList<>();

        OwnerDto ownerWithPet = new OwnerDto();
        owners.add(ownerWithPet.id(1).firstName("George").lastName("Franklin").address("110 W. Liberty St.").city("Madison").telephone("6085551023"));
        OwnerDto owner = new OwnerDto();
        owners.add(owner.id(2).firstName("Betty").lastName("Davis").address("638 Cardinal Ave.").city("Sun Prairie").telephone("6085551749"));
        owner = new OwnerDto();
        owners.add(owner.id(3).firstName("Eduardo").lastName("Rodriquez").address("2693 Commerce St.").city("McFarland").telephone("6085558763"));
        owner = new OwnerDto();
        owners.add(owner.id(4).firstName("Harold").lastName("Davis").address("563 Friendly St.").city("Windsor").telephone("6085553198"));

        PetTypeDto petType = new PetTypeDto();
        petType.id(2)
            .name("dog");

        pets = new ArrayList<>();
        PetDto pet = new PetDto();
        pets.add(pet.id(3)
            .name("Rosy")
            .birthDate(LocalDate.now())
            .type(petType));

        pet = new PetDto();
        pets.add(pet.id(4)
            .name("Jewel")
            .birthDate(LocalDate.now())
            .type(petType));
    }

    @Test
    @WithMockUser(roles = "OWNER_ADMIN")
    void testGetOwnersPageSuccess() throws Exception {
        var pageRequest = PageRequest.of(0, 2, Sort.by("id"));
        var pageOwners = ownerMapper.toOwners(owners.subList(0, 2)).stream().toList();
        given(this.clinicService.findOwners(null, pageRequest))
            .willReturn(new PageImpl<>(pageOwners, pageRequest, owners.size()));
        this.mockMvc.perform(get("/api/v2/owners?page=0&size=2")
                .accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isOk())
            .andExpect(content().contentType("application/json"))
            .andExpect(jsonPath("$.content[0].id").value(1))
            .andExpect(jsonPath("$.content[0].firstName").value("George"))
            .andExpect(jsonPath("$.content[1].id").value(2))
            .andExpect(jsonPath("$.content[1].firstName").value("Betty"))
            .andExpect(jsonPath("$.page").value(0))
            .andExpect(jsonPath("$.size").value(2))
            .andExpect(jsonPath("$.totalElements").value(4))
            .andExpect(jsonPath("$.totalPages").value(2));
    }

    @Test
    @WithMockUser(roles = "OWNER_ADMIN")
    void testGetPetsPageSuccess() throws Exception {
        var pageRequest = PageRequest.of(0, 5, Sort.by("id"));
        var pagePets = petMapper.toPets(pets).stream().toList();
        given(this.clinicService.findPets(pageRequest))
            .willReturn(new PageImpl<>(pagePets, pageRequest, pets.size()));
        this.mockMvc.perform(get("/api/v2/pets?page=0&size=5")
                .accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isOk())
            .andExpect(content().contentType("application/json"))
            .andExpect(jsonPath("$.content[0].id").value(3))
            .andExpect(jsonPath("$.content[0].name").value("Rosy"))
            .andExpect(jsonPath("$.page").value(0))
            .andExpect(jsonPath("$.size").value(5))
            .andExpect(jsonPath("$.totalElements").value(2))
            .andExpect(jsonPath("$.totalPages").value(1));
    }

    @Test
    @WithMockUser(roles = "OWNER_ADMIN")
    void testGetOwnersPageFilteredByLastName() throws Exception {
        var pageRequest = PageRequest.of(1, 1, Sort.by("id"));
        var davisOwners = ownerMapper.toOwners(List.of(owners.get(3))).stream().toList();
        given(this.clinicService.findOwners("Davis", pageRequest))
            .willReturn(new PageImpl<>(davisOwners, pageRequest, 2));
        this.mockMvc.perform(get("/api/v2/owners?lastName=Davis&page=1&size=1")
                .accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isOk())
            .andExpect(content().contentType("application/json"))
            .andExpect(jsonPath("$.content.length()").value(1))
            .andExpect(jsonPath("$.content[0].id").value(4))
            .andExpect(jsonPath("$.content[0].firstName").value("Harold"))
            .andExpect(jsonPath("$.content[0].lastName").value("Davis"))
            .andExpect(jsonPath("$.page").value(1))
            .andExpect(jsonPath("$.size").value(1))
            .andExpect(jsonPath("$.totalElements").value(2))
            .andExpect(jsonPath("$.totalPages").value(2));
        verify(this.clinicService).findOwners("Davis", pageRequest);
    }

    @Test
    @WithMockUser(roles = "OWNER_ADMIN")
    void testGetOwnersPageUsesDefaultPaging() throws Exception {
        var pageRequest = PageRequest.of(0, 20, Sort.by("id"));
        var allOwners = ownerMapper.toOwners(owners).stream().toList();
        given(this.clinicService.findOwners(null, pageRequest))
            .willReturn(new PageImpl<>(allOwners, pageRequest, owners.size()));
        this.mockMvc.perform(get("/api/v2/owners")
                .accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content.length()").value(4))
            .andExpect(jsonPath("$.page").value(0))
            .andExpect(jsonPath("$.size").value(20))
            .andExpect(jsonPath("$.totalElements").value(4))
            .andExpect(jsonPath("$.totalPages").value(1));
    }

    @Test
    @WithMockUser(roles = "OWNER_ADMIN")
    void testGetOwnersPageEmpty() throws Exception {
        var pageRequest = PageRequest.of(0, 5, Sort.by("id"));
        given(this.clinicService.findOwners("Unknown", pageRequest))
            .willReturn(new PageImpl<>(List.of(), pageRequest, 0));
        this.mockMvc.perform(get("/api/v2/owners?lastName=Unknown&page=0&size=5")
                .accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content").isEmpty())
            .andExpect(jsonPath("$.totalElements").value(0))
            .andExpect(jsonPath("$.totalPages").value(0));
    }

    @Test
    @WithMockUser(roles = "OWNER_ADMIN")
    void testListOwnersPageDefaultsWhenPagingArgumentsAreNull() {
        var pageRequest = PageRequest.of(0, 20, Sort.by("id"));
        given(this.clinicService.findOwners(null, pageRequest))
            .willReturn(new PageImpl<>(List.of(), pageRequest, 0));

        var response = ownerRestControllerV2.listOwnersPage(null, null, null);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(this.clinicService).findOwners(null, pageRequest);
    }

    @Test
    @WithMockUser(roles = "OWNER_ADMIN")
    void testListPetsPageDefaultsWhenPagingArgumentsAreNull() {
        var pageRequest = PageRequest.of(0, 20, Sort.by("id"));
        given(this.clinicService.findPets(pageRequest))
            .willReturn(new PageImpl<>(List.of(), pageRequest, 0));

        var response = petRestControllerV2.listPetsPage(null, null);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(this.clinicService).findPets(pageRequest);
    }

    @Test
    @WithMockUser(roles = "OWNER_ADMIN")
    void testGetPetsSecondPage() throws Exception {
        var pageRequest = PageRequest.of(1, 1, Sort.by("id"));
        var secondPage = petMapper.toPets(pets.subList(1, 2)).stream().toList();
        given(this.clinicService.findPets(pageRequest))
            .willReturn(new PageImpl<>(secondPage, pageRequest, pets.size()));
        this.mockMvc.perform(get("/api/v2/pets?page=1&size=1")
                .accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content.length()").value(1))
            .andExpect(jsonPath("$.content[0].id").value(4))
            .andExpect(jsonPath("$.content[0].name").value("Jewel"))
            .andExpect(jsonPath("$.content[0].type.name").value("dog"))
            .andExpect(jsonPath("$.page").value(1))
            .andExpect(jsonPath("$.totalElements").value(2))
            .andExpect(jsonPath("$.totalPages").value(2));
    }

    @Test
    @WithMockUser(roles = "VET_ADMIN")
    void testOwnersPageRequiresOwnerAdminRole() {
        assertThrows(AccessDeniedException.class,
            () -> ownerRestControllerV2.listOwnersPage(null, 0, 20));
        verify(this.clinicService, never()).findOwners(any(), any());
    }

    @Test
    @WithMockUser(roles = "VET_ADMIN")
    void testPetsPageRequiresOwnerAdminRole() {
        assertThrows(AccessDeniedException.class,
            () -> petRestControllerV2.listPetsPage(0, 20));
        verify(this.clinicService, never()).findPets(any());
    }
}

/*
 * Copyright 2016-2017 the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package org.springframework.samples.petclinic.rest.controller;

import org.springframework.samples.petclinic.rest.controller.v1.VetRestControllerV1;
import tools.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.samples.petclinic.mapper.VetMapper;
import org.springframework.samples.petclinic.model.Specialty;
import org.springframework.samples.petclinic.model.Vet;
import org.springframework.samples.petclinic.rest.advice.ExceptionControllerAdvice;
import org.springframework.samples.petclinic.service.ClinicService;
import org.springframework.samples.petclinic.service.clinicService.ApplicationTestConfig;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.web.WebAppConfiguration;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anySet;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Test class for {@link VetRestControllerV1}
 *
 * @author Vitaliy Fedoriv
 */
@SpringBootTest
@ContextConfiguration(classes=ApplicationTestConfig.class)
@WebAppConfiguration
class VetRestControllerV1Tests {

    @Autowired
    private VetRestControllerV1 vetRestControllerV1;

    @Autowired
    private VetMapper vetMapper;

	@MockitoBean
    private ClinicService clinicService;

    private MockMvc mockMvc;

    private List<Vet> vets;

    @BeforeEach
    void initVets(){
        this.mockMvc = MockMvcBuilders.standaloneSetup(vetRestControllerV1)
    			.setControllerAdvice(new ExceptionControllerAdvice())
    			.build();
    	vets = new ArrayList<Vet>();


    	Vet vet = new Vet();
    	vet.setId(1);
    	vet.setFirstName("James");
    	vet.setLastName("Carter");
    	vets.add(vet);

    	vet = new Vet();
    	vet.setId(2);
    	vet.setFirstName("Helen");
    	vet.setLastName("Leary");
    	vets.add(vet);

    	vet = new Vet();
    	vet.setId(3);
    	vet.setFirstName("Linda");
    	vet.setLastName("Douglas");
    	vets.add(vet);
    }

    @Test
    @WithMockUser(roles="VET_ADMIN")
    void testGetVetSuccess() throws Exception {
    	given(this.clinicService.findVetById(1)).willReturn(vets.get(0));
        this.mockMvc.perform(get("/api/vets/1")
        	.accept(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(status().isOk())
            .andExpect(content().contentType("application/json"))
            .andExpect(jsonPath("$.id").value(1))
            .andExpect(jsonPath("$.firstName").value("James"));
    }

    @Test
    @WithMockUser(roles="VET_ADMIN")
    void testGetVetNotFound() throws Exception {
    	given(this.clinicService.findVetById(999)).willReturn(null);
        this.mockMvc.perform(get("/api/vets/999")
        	.accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(roles="VET_ADMIN")
    void testGetAllVetsSuccess() throws Exception {
    	given(this.clinicService.findAllVets()).willReturn(vets);
        this.mockMvc.perform(get("/api/vets")
        	.accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isOk())
            .andExpect(content().contentType("application/json"))
            .andExpect(jsonPath("$.[0].id").value(1))
            .andExpect(jsonPath("$.[0].firstName").value("James"))
            .andExpect(jsonPath("$.[1].id").value(2))
            .andExpect(jsonPath("$.[1].firstName").value("Helen"));
    }

    @Test
    @WithMockUser(roles="VET_ADMIN")
    void testGetAllVetsNotFound() throws Exception {
    	vets.clear();
    	given(this.clinicService.findAllVets()).willReturn(vets);
        this.mockMvc.perform(get("/api/vets")
        	.accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(roles="VET_ADMIN")
    void testCreateVetSuccess() throws Exception {
    	Vet newVet = vets.get(0);
    	newVet.setId(999);
    	ObjectMapper mapper = new ObjectMapper();
        String newVetAsJSON = mapper.writeValueAsString(vetMapper.toVetDto(newVet));
    	this.mockMvc.perform(post("/api/vets")
    		.content(newVetAsJSON).accept(MediaType.APPLICATION_JSON_VALUE).contentType(MediaType.APPLICATION_JSON_VALUE))
    		.andExpect(status().isCreated());
    }

    @Test
    @WithMockUser(roles="VET_ADMIN")
    void testCreateVetError() throws Exception {
    	Vet newVet = vets.get(0);
    	newVet.setId(null);
    	newVet.setFirstName(null);
    	ObjectMapper mapper = new ObjectMapper();
        String newVetAsJSON = mapper.writeValueAsString(vetMapper.toVetDto(newVet));
    	this.mockMvc.perform(post("/api/vets")
        		.content(newVetAsJSON).accept(MediaType.APPLICATION_JSON_VALUE).contentType(MediaType.APPLICATION_JSON_VALUE))
        		.andExpect(status().isBadRequest());
     }

    @Test
    @WithMockUser(roles="VET_ADMIN")
    void testUpdateVetSuccess() throws Exception {
    	given(this.clinicService.findVetById(1)).willReturn(vets.get(0));
    	Vet newVet = vets.get(0);
    	newVet.setFirstName("James");
    	ObjectMapper mapper = new ObjectMapper();
        String newVetAsJSON = mapper.writeValueAsString(vetMapper.toVetDto(newVet));
    	this.mockMvc.perform(put("/api/vets/1")
    		.content(newVetAsJSON).accept(MediaType.APPLICATION_JSON_VALUE).contentType(MediaType.APPLICATION_JSON_VALUE))
        	.andExpect(content().contentType("application/json"))
        	.andExpect(status().isNoContent());

    	this.mockMvc.perform(get("/api/vets/1")
           	.accept(MediaType.APPLICATION_JSON).contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(status().isOk())
            .andExpect(content().contentType("application/json"))
            .andExpect(jsonPath("$.id").value(1))
            .andExpect(jsonPath("$.firstName").value("James"));

    }

    @Test
    @WithMockUser(roles="VET_ADMIN")
    void testUpdateVetError() throws Exception {
    	Vet newVet = vets.get(0);
    	newVet.setFirstName(null);
    	ObjectMapper mapper = new ObjectMapper();
        String newVetAsJSON = mapper.writeValueAsString(vetMapper.toVetDto(newVet));
    	this.mockMvc.perform(put("/api/vets/1")
    		.content(newVetAsJSON).accept(MediaType.APPLICATION_JSON_VALUE).contentType(MediaType.APPLICATION_JSON_VALUE))
        	.andExpect(status().isBadRequest());
     }

    @Test
    @WithMockUser(roles="VET_ADMIN")
    void testDeleteVetSuccess() throws Exception {
    	Vet newVet = vets.get(0);
    	ObjectMapper mapper = new ObjectMapper();
        String newVetAsJSON = mapper.writeValueAsString(vetMapper.toVetDto(newVet));
    	given(this.clinicService.findVetById(1)).willReturn(vets.get(0));
    	this.mockMvc.perform(delete("/api/vets/1")
    		.content(newVetAsJSON).accept(MediaType.APPLICATION_JSON_VALUE).contentType(MediaType.APPLICATION_JSON_VALUE))
        	.andExpect(status().isNoContent());
    }

    @Test
    @WithMockUser(roles="VET_ADMIN")
    void testDeleteVetError() throws Exception {
    	Vet newVet = vets.get(0);
    	ObjectMapper mapper = new ObjectMapper();
        String newVetAsJSON = mapper.writeValueAsString(vetMapper.toVetDto(newVet));
    	given(this.clinicService.findVetById(999)).willReturn(null);
    	this.mockMvc.perform(delete("/api/vets/999")
    		.content(newVetAsJSON).accept(MediaType.APPLICATION_JSON_VALUE).contentType(MediaType.APPLICATION_JSON_VALUE))
        	.andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(roles="VET_ADMIN")
    void testCreateVetWithSpecialtiesResolvesPersistedSpecialties() throws Exception {
        Vet newVet = vets.get(0);
        newVet.setId(999);
        newVet.addSpecialty(specialty(42, "radiology"));
        given(this.clinicService.findSpecialtiesByNameIn(Set.of("radiology")))
            .willReturn(List.of(specialty(1, "radiology")));
        ObjectMapper mapper = new ObjectMapper();
        String newVetAsJSON = mapper.writeValueAsString(vetMapper.toVetDto(newVet));

        this.mockMvc.perform(post("/api/vets")
                .content(newVetAsJSON).accept(MediaType.APPLICATION_JSON_VALUE).contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(status().isCreated())
            .andExpect(header().string("Location", "/api/vets/999"))
            .andExpect(jsonPath("$.firstName").value("James"))
            .andExpect(jsonPath("$.specialties[0].id").value(1))
            .andExpect(jsonPath("$.specialties[0].name").value("radiology"));

        verify(this.clinicService).saveVet(any(Vet.class));
    }

    @Test
    @WithMockUser(roles="VET_ADMIN")
    void testCreateVetWithoutSpecialtiesDoesNotLookUpSpecialties() throws Exception {
        Vet newVet = vets.get(1);
        newVet.setId(998);
        ObjectMapper mapper = new ObjectMapper();
        String newVetAsJSON = mapper.writeValueAsString(vetMapper.toVetDto(newVet));

        this.mockMvc.perform(post("/api/vets")
                .content(newVetAsJSON).accept(MediaType.APPLICATION_JSON_VALUE).contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.specialties").isEmpty());

        verify(this.clinicService, never()).findSpecialtiesByNameIn(anySet());
        verify(this.clinicService).saveVet(any(Vet.class));
    }

    @Test
    @WithMockUser(roles="VET_ADMIN")
    void testUpdateVetReplacesSpecialties() throws Exception {
        Vet currentVet = vets.get(2);
        currentVet.addSpecialty(specialty(1, "radiology"));
        given(this.clinicService.findVetById(3)).willReturn(currentVet);
        given(this.clinicService.findSpecialtiesByNameIn(Set.of("surgery")))
            .willReturn(List.of(specialty(2, "surgery")));

        Vet update = new Vet();
        update.setId(3);
        update.setFirstName("Lindsey");
        update.setLastName("Douglas-Smith");
        update.addSpecialty(specialty(42, "surgery"));
        ObjectMapper mapper = new ObjectMapper();
        String updateAsJSON = mapper.writeValueAsString(vetMapper.toVetDto(update));

        this.mockMvc.perform(put("/api/vets/3")
                .content(updateAsJSON).accept(MediaType.APPLICATION_JSON_VALUE).contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(status().isNoContent());

        assertThat(currentVet.getFirstName()).isEqualTo("Lindsey");
        assertThat(currentVet.getLastName()).isEqualTo("Douglas-Smith");
        assertThat(currentVet.getSpecialties()).hasSize(1);
        assertThat(currentVet.getSpecialties().get(0).getId()).isEqualTo(2);
        assertThat(currentVet.getSpecialties().get(0).getName()).isEqualTo("surgery");
        verify(this.clinicService).saveVet(currentVet);
    }

    @Test
    @WithMockUser(roles="VET_ADMIN")
    void testUpdateVetWithEmptySpecialtiesClearsSpecialties() throws Exception {
        Vet currentVet = vets.get(1);
        currentVet.addSpecialty(specialty(1, "radiology"));
        given(this.clinicService.findVetById(2)).willReturn(currentVet);

        Vet update = new Vet();
        update.setId(2);
        update.setFirstName("Helen");
        update.setLastName("Leary");
        ObjectMapper mapper = new ObjectMapper();
        String updateAsJSON = mapper.writeValueAsString(vetMapper.toVetDto(update));

        this.mockMvc.perform(put("/api/vets/2")
                .content(updateAsJSON).accept(MediaType.APPLICATION_JSON_VALUE).contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(status().isNoContent());

        assertThat(currentVet.getNrOfSpecialties()).isZero();
        verify(this.clinicService, never()).findSpecialtiesByNameIn(anySet());
        verify(this.clinicService).saveVet(currentVet);
    }

    @Test
    @WithMockUser(roles="VET_ADMIN")
    void testUpdateVetNotFound() throws Exception {
        given(this.clinicService.findVetById(999)).willReturn(null);
        ObjectMapper mapper = new ObjectMapper();
        String vetAsJSON = mapper.writeValueAsString(vetMapper.toVetDto(vets.get(0)));

        this.mockMvc.perform(put("/api/vets/999")
                .content(vetAsJSON).accept(MediaType.APPLICATION_JSON_VALUE).contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(status().isNotFound());

        verify(this.clinicService, never()).saveVet(any(Vet.class));
    }

    @Test
    @WithMockUser(roles="VET_ADMIN")
    void testDeleteVetCallsService() throws Exception {
        given(this.clinicService.findVetById(1)).willReturn(vets.get(0));

        this.mockMvc.perform(delete("/api/vets/1").accept(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(status().isNoContent());

        verify(this.clinicService).deleteVet(vets.get(0));
    }

    @Test
    @WithMockUser(roles="OWNER_ADMIN")
    void testListVetsRequiresVetAdminRole() {
        assertThrows(AccessDeniedException.class, () -> vetRestControllerV1.listVets());
        verify(this.clinicService, never()).findAllVets();
    }

    private static Specialty specialty(int id, String name) {
        Specialty specialty = new Specialty();
        specialty.setId(id);
        specialty.setName(name);
        return specialty;
    }

}

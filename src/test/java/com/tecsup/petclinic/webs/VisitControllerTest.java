package com.tecsup.petclinic.webs;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.jayway.jsonpath.JsonPath;
import com.tecsup.petclinic.dtos.VisitDTO;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.ResultActions;

import static org.hamcrest.CoreMatchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@AutoConfigureMockMvc
@SpringBootTest
@Slf4j
public class VisitControllerTest {
    private static final ObjectMapper om = new ObjectMapper();

    @Autowired
    private MockMvc mockMvc;

    /**
     * Prueba que se listen todas las visitas de data.sql
     * @throws Exception
     */
    @Test
    public void testFindAllVisits() throws Exception {

        int NRO_RECORDS = 6;

        final int ID_FIRST_RECORD = 1;

        this.mockMvc.perform(get("/visits"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(jsonPath("$.size()", is(NRO_RECORDS)))
                .andExpect(jsonPath("$[0].id", is(ID_FIRST_RECORD)));
    }

    /**
     * Prueba que se pueda encontrar una visita por ID (ID=1 de data.sql)
     * @throws Exception
     */
    @Test
    public void testFindVisitOK() throws Exception {

        final int VISIT_ID = 1;
        final int PET_ID = 7;
        final int VET_ID = 2;
        final String VISIT_DATE = "2010-03-04";
        final String DESCRIPTION = "rabies shot";
        final double COST = 45.00;

        this.mockMvc.perform(get("/visits/" + VISIT_ID))
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(VISIT_ID)))
                .andExpect(jsonPath("$.petId", is(PET_ID)))
                .andExpect(jsonPath("$.vetId", is(VET_ID)))
                .andExpect(jsonPath("$.visitDate", is(VISIT_DATE)))
                .andExpect(jsonPath("$.description", is(DESCRIPTION)))
                .andExpect(jsonPath("$.cost", is(COST)));
    }

    /**
     * Prueba que falle al buscar un ID que no existe
     * @throws Exception
     */
    @Test
    public void testFindVisitKO() throws Exception {
        // ID que no existe
        mockMvc.perform(get("/visits/666"))
                .andExpect(status().isNotFound());
    }

    /**
     * Prueba la creación de una nueva visita
     * @throws Exception
     */
    @Test
    public void testCreateVisit() throws Exception {

        final int PET_ID = 3;
        final int VET_ID = 1;
        final String VISIT_DATE = "2025-10-05";
        final String DESCRIPTION = "Vaccination";
        final double COST = 50.00;

        VisitDTO newVisitDTO = VisitDTO.builder()
                .petId(PET_ID)
                .vetId(VET_ID)
                .visitDate(VISIT_DATE)
                .description(DESCRIPTION)
                .cost(COST)
                .build();

        ResultActions mvcActions = this.mockMvc.perform(post("/visits")
                        .content(om.writeValueAsString(newVisitDTO))
                        .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.petId", is(PET_ID)))
                .andExpect(jsonPath("$.vetId", is(VET_ID)))
                .andExpect(jsonPath("$.visitDate", is(VISIT_DATE)))
                .andExpect(jsonPath("$.description", is(DESCRIPTION)))
                .andExpect(jsonPath("$.cost", is(COST)));

        String response = mvcActions.andReturn().getResponse().getContentAsString();
        Integer id = JsonPath.parse(response).read("$.id");
        mockMvc.perform(delete("/visits/" + id));
    }

    /**
     * Prueba el borrado de una visita
     * @throws Exception
     */
    @Test
    public void testDeleteVisit() throws Exception {

        VisitDTO newVisitDTO = VisitDTO.builder()
                .petId(4)
                .vetId(3)
                .visitDate("2025-11-11")
                .description("To be deleted")
                .cost(10.00)
                .build();

        ResultActions mvcActions = mockMvc.perform(post("/visits")
                        .content(om.writeValueAsString(newVisitDTO))
                        .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status().isCreated());

        String response = mvcActions.andReturn().getResponse().getContentAsString();
        Integer id = JsonPath.parse(response).read("$.id");

        mockMvc.perform(delete("/visits/" + id))
                .andExpect(status().isOk());

        mockMvc.perform(get("/visits/" + id))
                .andExpect(status().isNotFound());
    }

    /**
     * Prueba que falle al borrar un ID que no existe
     * @throws Exception
     */
    @Test
    public void testDeleteVisitKO() throws Exception {
        mockMvc.perform(delete("/visits/1000"))
                .andExpect(status().isNotFound());
    }

    /**
     * Prueba la actualización de una visita
     * @throws Exception
     */
    @Test
    public void testUpdateVisit() throws Exception {

        VisitDTO newVisitDTO = VisitDTO.builder()
                .petId(5)
                .vetId(4)
                .visitDate("2025-12-01")
                .description("Initial Checkup")
                .cost(30.00)
                .build();

        ResultActions mvcActions = mockMvc.perform(post("/visits")
                        .content(om.writeValueAsString(newVisitDTO))
                        .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status().isCreated());

        String response = mvcActions.andReturn().getResponse().getContentAsString();
        Integer id = JsonPath.parse(response).read("$.id");

        final int UP_PET_ID = 6;
        final int UP_VET_ID = 5;
        final String UP_VISIT_DATE = "2026-01-10";
        final String UP_DESCRIPTION = "Follow-up Visit";
        final double UP_COST = 40.00;

        VisitDTO updatedVisitDTO = VisitDTO.builder()
                .petId(UP_PET_ID)
                .vetId(UP_VET_ID)
                .visitDate(UP_VISIT_DATE)
                .description(UP_DESCRIPTION)
                .cost(UP_COST)
                .build();

        mockMvc.perform(put("/visits/" + id)
                        .content(om.writeValueAsString(updatedVisitDTO))
                        .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(id)))
                .andExpect(jsonPath("$.petId", is(UP_PET_ID)))
                .andExpect(jsonPath("$.vetId", is(UP_VET_ID)))
                .andExpect(jsonPath("$.visitDate", is(UP_VISIT_DATE)))
                .andExpect(jsonPath("$.description", is(UP_DESCRIPTION)))
                .andExpect(jsonPath("$.cost", is(UP_COST)));

        mockMvc.perform(delete("/visits/" + id))
                .andExpect(status().isOk());
    }
}

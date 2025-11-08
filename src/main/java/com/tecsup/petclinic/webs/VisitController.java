package com.tecsup.petclinic.webs;

import com.tecsup.petclinic.dtos.VisitDTO;
import com.tecsup.petclinic.entities.Visit;
import com.tecsup.petclinic.exceptions.VisitNotFoundException;
import com.tecsup.petclinic.mapper.VisitMapper;
import com.tecsup.petclinic.services.VisitService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@Slf4j
public class VisitController {
    private VisitService visitService;
    private VisitMapper mapper;

    public VisitController(VisitService visitService, VisitMapper mapper){
        this.visitService = visitService;
        this.mapper = mapper ;
    }

    @GetMapping(value = "/visits")
    public ResponseEntity<List<VisitDTO>> findAllVisits() {
        List<Visit> visits = visitService.findAll();
        visits.forEach(item -> log.info("Visit >>  {} ", item));

        List<VisitDTO> visitsTO = this.mapper.mapToDtoList(visits);
        visitsTO.forEach(item -> log.info("VisitTO >>  {} ", item));

        return ResponseEntity.ok(visitsTO);
    }

    @PostMapping(value = "/visits")
    @ResponseStatus(HttpStatus.CREATED)
    ResponseEntity<VisitDTO> create(@RequestBody VisitDTO visitTO) {
        VisitDTO newVisitTO = visitService.create(visitTO);
        return  ResponseEntity.status(HttpStatus.CREATED).body(newVisitTO);
    }

    @GetMapping(value = "/visits/{id}")
    ResponseEntity<VisitDTO> findById(@PathVariable Integer id) {
        VisitDTO visitDto = null;
        try {
            visitDto = visitService.findById(id);
        } catch (VisitNotFoundException e) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(visitDto);
    }

    @PutMapping(value = "/visits/{id}")
    ResponseEntity<VisitDTO>  update(@RequestBody VisitDTO visitTO, @PathVariable Integer id) {

        VisitDTO updateVisitDto = null;

        try {
            updateVisitDto = visitService.findById(id);

            updateVisitDto.setPetId(visitTO.getPetId());
            updateVisitDto.setVetId(visitTO.getVetId());
            updateVisitDto.setVisitDate(visitTO.getVisitDate());
            updateVisitDto.setDescription(visitTO.getDescription());
            updateVisitDto.setCost(visitTO.getCost());

            visitService.update(updateVisitDto);

        } catch (VisitNotFoundException e) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(updateVisitDto);
    }

    @DeleteMapping(value = "/visits/{id}")
    ResponseEntity<String> delete(@PathVariable Integer id) {
        try {
            visitService.delete(id);
            return ResponseEntity.ok(" Delete ID :" + id);
        } catch (VisitNotFoundException e) {
            return ResponseEntity.notFound().build();
        }
    }
}

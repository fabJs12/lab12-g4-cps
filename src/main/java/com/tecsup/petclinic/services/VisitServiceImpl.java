package com.tecsup.petclinic.services;

import com.tecsup.petclinic.dtos.VisitDTO;
import com.tecsup.petclinic.entities.Visit;
import com.tecsup.petclinic.exceptions.VisitNotFoundException;
import com.tecsup.petclinic.mapper.VisitMapper;
import com.tecsup.petclinic.repositories.VisitRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@Slf4j
public class VisitServiceImpl implements VisitService {
    VisitRepository visitRepository;
    VisitMapper visitMapper;

    public VisitServiceImpl(VisitRepository visitRepository, VisitMapper visitMapper) {
        this.visitRepository = visitRepository;
        this.visitMapper = visitMapper;
    }

    @Override
    public VisitDTO create(VisitDTO visitDTO) {
        Visit newVisit = visitMapper.mapToEntity(visitDTO);
        newVisit.setId(null);
        Visit savedVisit = visitRepository.save(newVisit);
        log.info("Visit created: {}", savedVisit);
        return visitMapper.mapToDto(savedVisit);
    }

    @Override
    public VisitDTO update(VisitDTO visitDTO) {
        Visit updVisit = visitRepository.save(visitMapper.mapToEntity(visitDTO));
        log.info("Visit updated: {}", updVisit);
        return visitMapper.mapToDto(updVisit);
    }

    @Override
    public void delete(Integer id) throws VisitNotFoundException {
        VisitDTO visit = findById(id);
        visitRepository.delete(this.visitMapper.mapToEntity(visit));
        log.info("Visit deleted: {}", id);
    }

    @Override
    public VisitDTO findById(Integer id) throws VisitNotFoundException {
        Optional<Visit> visit = visitRepository.findById(id);

        if ( !visit.isPresent())
            throw new VisitNotFoundException("Record not found...!");

        return this.visitMapper.mapToDto(visit.get());
    }

    @Override
    public List<Visit> findByPetId(Integer petId) {
        List<Visit> visits = visitRepository.findByPetId(petId);
        visits.forEach(visit -> log.info("" + visit));
        return visits;
    }

    @Override
    public List<Visit> findByVetId(Integer vetId) {
        List<Visit> visits = visitRepository.findByVetId(vetId);
        visits.forEach(visit -> log.info("" + visit));
        return visits;
    }

    @Override
    public List<Visit> findAll() {
        return visitRepository.findAll();
    }
}

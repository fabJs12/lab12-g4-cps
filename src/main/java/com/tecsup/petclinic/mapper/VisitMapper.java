package com.tecsup.petclinic.mapper;

import com.tecsup.petclinic.dtos.VisitDTO;
import com.tecsup.petclinic.entities.Visit;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.NullValueMappingStrategy;
import org.mapstruct.factory.Mappers;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

@Mapper(componentModel = "spring", nullValueMappingStrategy =  NullValueMappingStrategy.RETURN_DEFAULT)
public interface VisitMapper {

    VisitMapper INSTANCE = Mappers.getMapper(VisitMapper.class);

    @Mapping(source = "visitDate", target = "visitDate")
    Visit mapToEntity(VisitDTO visitDTO);

    default Date stringToDate(String dateStr) {
        if (dateStr == null || dateStr.isEmpty()) return null;
        Date date = null;
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
        try {
            date = dateFormat.parse(dateStr);
        } catch (ParseException e) {
            e.printStackTrace();
        }
        return date;
    }

    @Mapping(source = "visitDate", target = "visitDate")
    VisitDTO mapToDto(Visit visit);

    default String dateToString(Date date) {
        if (date != null ) {
            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
            return dateFormat.format(date);
        } else {
            return "";
        }
    }

    List<VisitDTO> mapToDtoList(List<Visit> visitList);

    List<Visit> mapToEntityList(List<VisitDTO> visitDTOList);
}

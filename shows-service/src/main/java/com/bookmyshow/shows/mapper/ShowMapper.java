package com.bookmyshow.shows.mapper;

import com.bookmyshow.shows.dto.response.ShowResponse;
import com.bookmyshow.shows.entity.Show;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface ShowMapper {

    ShowResponse toResponse(Show show);
}

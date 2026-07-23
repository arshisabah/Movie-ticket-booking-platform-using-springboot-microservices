package com.bookmyshow.screens.mapper;

import com.bookmyshow.screens.dto.request.CreateScreenRequest;
import com.bookmyshow.screens.dto.request.UpdateScreenRequest;
import com.bookmyshow.screens.dto.response.ScreenResponse;
import com.bookmyshow.screens.entity.Screen;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(componentModel = "spring")
public interface ScreenMapper {

    Screen toEntity(CreateScreenRequest request);

    ScreenResponse toResponse(Screen screen);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateEntityFromRequest(UpdateScreenRequest request, @MappingTarget Screen screen);
}

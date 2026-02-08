package com.example.backend.mapper;

import com.example.backend.dto.ItemDto;
import com.example.backend.entity.Item;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface ItemMapper {

    ItemDto toDto(Item item);

    Item toEntity(ItemDto itemDto);

}

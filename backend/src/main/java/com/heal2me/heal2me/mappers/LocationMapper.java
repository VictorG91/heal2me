package com.heal2me.heal2me.mappers;

import com.heal2me.heal2me.dto.response.ProvinceResponse;
import com.heal2me.heal2me.dto.response.RegionResponse;
import com.heal2me.heal2me.entities.Province;
import com.heal2me.heal2me.entities.Region;
import java.util.List;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface LocationMapper {

    RegionResponse toResponse(Region region);

    ProvinceResponse toResponse(Province province);

    List<RegionResponse> toRegionResponseList(List<Region> regions);

    List<ProvinceResponse> toProvinceResponseList(List<Province> provinces);
}

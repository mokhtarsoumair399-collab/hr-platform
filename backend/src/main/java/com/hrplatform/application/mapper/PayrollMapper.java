package com.hrplatform.application.mapper;

import com.hrplatform.application.dto.PayrollDtos.PayrollResponse;
import com.hrplatform.domain.model.PayrollRun;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface PayrollMapper {
  @Mapping(target = "netPay", expression = "java(run.netPay())")
  PayrollResponse toResponse(PayrollRun run);
}

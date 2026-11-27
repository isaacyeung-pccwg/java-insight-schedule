package com.pccw.schedule.dao.impl;

import static org.mockito.Mockito.when;

import java.time.LocalDate;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Matchers;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;

@ExtendWith(MockitoExtension.class)
class InsightDaoImplTest {

  @Mock NamedParameterJdbcTemplate jdbcTemplate;

  @Test
  void getGenericCodeDescriptionByCodeTypeCodeCatAndCodeValue_returnString() {
    when(jdbcTemplate.queryForObject(
            Mockito.anyString(),
            Matchers.<MapSqlParameterSource>any(),
            Matchers.<Class<String>>any()))
        .thenReturn("Active");
    InsightDaoImpl insightDao = new InsightDaoImpl(jdbcTemplate);
    //    ReflectionTestUtils.setField(insightDao, "insightJdbcTemplate", jdbcTemplate);
    Assertions.assertEquals(
        "Active",
        insightDao.getGenericCodeDescriptionByCodeTypeCodeCatAndCodeValue(
            "SysDefault", "ECCardFlag", "A"));
  }

  @Test
  void getSqlQueryForDate_returnString() {
    InsightDaoImpl insightDao = new InsightDaoImpl(jdbcTemplate);
    Assertions.assertEquals(
        "'2019-08-20'", insightDao.getSqlQueryForDate(LocalDate.of(2019, 8, 20)));
    Assertions.assertEquals("NOW() - INTERVAL 1 DAY", insightDao.getSqlQueryForDate(null));
  }
}

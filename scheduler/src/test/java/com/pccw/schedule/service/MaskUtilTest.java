package com.pccw.schedule.service;

import static org.hamcrest.CoreMatchers.equalTo;
import static org.hamcrest.MatcherAssert.assertThat;

import com.pccw.schedule.util.MaskUtil;
import org.junit.jupiter.api.Test;

class MaskUtilTest {

  @Test
  void mask() {
    assertThat("xxxxxxxxxxxx1111", equalTo(MaskUtil.mask("4444333322221111", 4, "x", true)));
    assertThat("4444xxxxxxxxxxxx", equalTo(MaskUtil.mask("4444333322221111", 4, "x", false)));
    assertThat("##########221111", equalTo(MaskUtil.mask("4444333322221111", 6, "#", true)));
    assertThat("4444333322221111", equalTo(MaskUtil.mask("4444333322221111", 16, "#", true)));
    assertThat("4444333322221111", equalTo(MaskUtil.mask("4444333322221111", 26, "#", true)));

    assertThat("#######V3Fxxw", equalTo(MaskUtil.mask("IrnLUydV3Fxxw", 6, "#", true)));
    assertThat("0xx", equalTo(MaskUtil.mask("020", 1, "x", false)));
    assertThat("4444333322221111", equalTo(MaskUtil.mask("4444333322221111", 26, "#", true)));
  }
}

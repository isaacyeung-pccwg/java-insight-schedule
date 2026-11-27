package com.pccw.fileservice.service;

import java.util.List;

public interface BAMLService {

  List<String> uploadReportsToBAML();

  void downloadCSVFromBAML();
}

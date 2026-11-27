package com.pccw.fileservice.controller;

import com.pccw.fileservice.service.BAMLService;
import com.pccw.fileservice.service.SFTPService;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/files")
public class FileServiceController {

  @Autowired
  private BAMLService bamlService;
  @Autowired
  private SFTPService sftpService;

  @PostMapping("/_upload")
  public ResponseEntity upload() {
    List<String> uploadedFileNames = bamlService.uploadReportsToBAML();
    return ResponseEntity.ok(uploadedFileNames);
  }

  @PostMapping("/_download")
  public ResponseEntity download() {
    bamlService.downloadCSVFromBAML();
    return ResponseEntity.ok().build();
  }

  @GetMapping
  public ResponseEntity lsRemote(@RequestParam("remotePath") String remotePath) {
    return ResponseEntity.ok(sftpService.ls(remotePath));
  }
}

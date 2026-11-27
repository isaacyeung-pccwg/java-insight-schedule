package com.pccw.service.cryptography;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.is;

import com.pccw.common.service.cryptography.DecryptionService;
import com.pccw.common.service.cryptography.EncryptionService;
import com.pccw.common.service.cryptography.impl.DecryptionServiceImpl;
import com.pccw.common.service.cryptography.impl.EncryptionServiceImpl;
import java.io.File;
import java.io.PrintWriter;
import org.apache.commons.io.FileUtils;
import org.apache.commons.lang3.RandomStringUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class EncryptionAndDecryptionTest {

  private EncryptionService encryptionService;
  private DecryptionService decryptionService;

  @BeforeEach
  void setUp() {
    encryptionService = new EncryptionServiceImpl();
    decryptionService = new DecryptionServiceImpl();
  }

//  @Test
  void encryption_decryption_test() throws Exception {
    File testFile = new File("text.txt");
    testFile.deleteOnExit();

    PrintWriter writer = new PrintWriter(testFile, "UTF-8");
    writer.println("The first line");
    writer.println();
    writer.println("The second line");
    writer.flush();
    writer.close();

    String key = RandomStringUtils.randomAlphabetic(16);
    File output = encryptionService.encryptFile(testFile, key);
    output.deleteOnExit();

    assertThat(output.exists(), is(true));
    assertThat(
        FileUtils.readFileToString(decryptionService.decryptFile(output, key), "UTF-8"),
        equalTo("The first line\r\n\r\nThe second line\r\n"));
  }
}

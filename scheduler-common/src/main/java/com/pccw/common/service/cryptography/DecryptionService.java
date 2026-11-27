package com.pccw.common.service.cryptography;

import java.io.File;

public interface DecryptionService {

  File decryptFile(File input, String key);
}

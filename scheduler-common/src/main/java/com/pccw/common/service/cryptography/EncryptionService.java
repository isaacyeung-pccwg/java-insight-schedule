package com.pccw.common.service.cryptography;

import java.io.File;

public interface EncryptionService {

  File encryptFile(File input, String key);
}

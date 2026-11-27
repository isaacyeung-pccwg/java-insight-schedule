package com.pccw.common.service.cryptography.impl;

import static com.pccw.common.service.CommonConstant.CIPHER_MODE;
import static com.pccw.common.service.CommonConstant.ENCRYPTED_FILE_SUFFIX;
import static com.pccw.common.service.CommonConstant.IV_LENGTH_BYTE;
import static com.pccw.common.service.CommonConstant.KEY_GENERATOR_ALGORITHM;
import static com.pccw.common.service.CommonConstant.TAG_LENGTH_BIT;

import com.pccw.common.exception.BadFileException;
import com.pccw.common.exception.EncryptionException;
import com.pccw.common.service.cryptography.EncryptionService;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.security.InvalidAlgorithmParameterException;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import javax.crypto.BadPaddingException;
import javax.crypto.Cipher;
import javax.crypto.IllegalBlockSizeException;
import javax.crypto.NoSuchPaddingException;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import org.apache.commons.io.FileUtils;
import org.apache.commons.io.IOUtils;

public class EncryptionServiceImpl implements EncryptionService {

  private final SecureRandom secureRandom = new SecureRandom();

  @Override
  public File encryptFile(File input, String key) {

    if (!input.exists() || !input.isFile()) {
      throw new BadFileException("Bad file:" + input);
    }

    File outputFile = new File(input.getPath() + ENCRYPTED_FILE_SUFFIX);
    byte[] iv = new byte[IV_LENGTH_BYTE];
    secureRandom.nextBytes(iv);
    byte[] encrypted;

    try {
      Cipher cipher = Cipher.getInstance(CIPHER_MODE);

      cipher.init(
          Cipher.ENCRYPT_MODE,
          new SecretKeySpec(key.getBytes(), KEY_GENERATOR_ALGORITHM),
          new GCMParameterSpec(TAG_LENGTH_BIT, iv));

      encrypted = cipher.doFinal(IOUtils.toByteArray(new FileInputStream(input)));

      ByteBuffer byteBuffer = ByteBuffer.allocate(1 + iv.length + encrypted.length);
      byteBuffer.put((byte) iv.length);
      byteBuffer.put(iv);
      byteBuffer.put(encrypted);

      FileUtils.writeByteArrayToFile(outputFile, byteBuffer.array());
    } catch (NoSuchAlgorithmException
        | NoSuchPaddingException
        | InvalidKeyException
        | IOException
        | InvalidAlgorithmParameterException
        | IllegalBlockSizeException
        | BadPaddingException e) {
      throw new EncryptionException("Error occurred during encryption:" + e.getMessage(), e);
    }
    return outputFile;
  }
}

package com.pccw.common.service.cryptography.impl;

import static com.pccw.common.service.CommonConstant.CIPHER_MODE;
import static com.pccw.common.service.CommonConstant.ENCRYPTED_FILE_SUFFIX;
import static com.pccw.common.service.CommonConstant.KEY_GENERATOR_ALGORITHM;
import static com.pccw.common.service.CommonConstant.TAG_LENGTH_BIT;

import com.pccw.common.exception.DecryptionException;
import com.pccw.common.service.cryptography.DecryptionService;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.security.InvalidAlgorithmParameterException;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import javax.crypto.BadPaddingException;
import javax.crypto.Cipher;
import javax.crypto.IllegalBlockSizeException;
import javax.crypto.NoSuchPaddingException;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import org.apache.commons.io.FileUtils;
import org.apache.commons.io.IOUtils;

public class DecryptionServiceImpl implements DecryptionService {

  @Override
  public File decryptFile(File input, String key) {
    File outputFile = new File(input.getPath().replace(ENCRYPTED_FILE_SUFFIX, ""));
    // decrypt
    try (FileInputStream fileIn = new FileInputStream(input)) {

      ByteBuffer byteBuffer = ByteBuffer.wrap(IOUtils.toByteArray(fileIn));
      int ivLength = byteBuffer.get();
      byte[] iv = new byte[ivLength];
      byteBuffer.get(iv);
      byte[] encrypted = new byte[byteBuffer.remaining()];
      byteBuffer.get(encrypted);

      SecretKey secretKey = new SecretKeySpec(key.getBytes(), KEY_GENERATOR_ALGORITHM);

      Cipher cipher = Cipher.getInstance(CIPHER_MODE);
      cipher.init(Cipher.DECRYPT_MODE, secretKey, new GCMParameterSpec(TAG_LENGTH_BIT, iv));

      byte[] decrypted = cipher.doFinal(encrypted);

      FileUtils.writeByteArrayToFile(outputFile, decrypted);
    } catch (IOException
        | InvalidKeyException
        | InvalidAlgorithmParameterException
        | IllegalBlockSizeException
        | BadPaddingException
        | NoSuchAlgorithmException
        | NoSuchPaddingException e) {
      throw new DecryptionException("Error occurred during decryption:" + e.getMessage(), e);
    }

    return outputFile;
  }
}

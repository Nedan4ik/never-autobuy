#include "Cryptor.h"
#include <Windows.h>
#include <wincrypt.h>
#include <vector>
#include <string>
#include <stdexcept>

#pragma comment(lib, "Crypt32.lib")

// Константы: IV и ключ AES
const BYTE FIXED_IV[16] = {
    0x00, 0x01, 0x02, 0x03,
    0x04, 0x05, 0x06, 0x07,
    0x08, 0x09, 0x0A, 0x0B,
    0x0C, 0x0D, 0x0E, 0x0F
};

const BYTE AES_KEY[32] = {
    0x56, 0x54, 0x2F, 0x71, 0x76, 0x46, 0x61, 0x7A,
    0x4C, 0x2B, 0x57, 0x32, 0x69, 0x75, 0x77, 0x7A,
    0x70, 0x78, 0x62, 0x5A, 0x58, 0x72, 0x36, 0x57,
    0x46, 0x55, 0x62, 0x75, 0x45, 0x33, 0x76, 0x39
};

// Base64 encode
std::string base64_encode(const BYTE* data, DWORD len) {
    DWORD outLen = 0;
    if (!CryptBinaryToStringA(data, len, CRYPT_STRING_BASE64 | CRYPT_STRING_NOCRLF, NULL, &outLen))
        throw std::runtime_error("Base64 size calc failed");

    std::string encoded(outLen, '\0');
    if (!CryptBinaryToStringA(data, len, CRYPT_STRING_BASE64 | CRYPT_STRING_NOCRLF, encoded.data(), &outLen))
        throw std::runtime_error("Base64 encode failed");

    // Удаляем лишний завершающий нуль из строки
    if (!encoded.empty() && encoded.back() == '\0')
        encoded.pop_back();

    return encoded;
}

// Base64 decode
std::vector<BYTE> base64_decode(const std::string& encoded) {
    DWORD outLen = 0;
    if (!CryptStringToBinaryA(encoded.c_str(), 0, CRYPT_STRING_BASE64, NULL, &outLen, NULL, NULL))
        throw std::runtime_error("Base64 decode size failed");

    std::vector<BYTE> decoded(outLen);
    if (!CryptStringToBinaryA(encoded.c_str(), 0, CRYPT_STRING_BASE64, decoded.data(), &outLen, NULL, NULL))
        throw std::runtime_error("Base64 decode failed");

    return decoded;
}

// AES encrypt
std::vector<BYTE> aes_encrypt(const std::string& plainText) {
    HCRYPTPROV hProv = NULL;
    HCRYPTKEY hKey = NULL;
    HCRYPTHASH hHash = NULL;

    std::vector<BYTE> buffer(plainText.begin(), plainText.end());
    DWORD len = (DWORD)buffer.size();
    buffer.resize(len + 16); // резерв для паддинга

    if (!CryptAcquireContext(&hProv, NULL, NULL, PROV_RSA_AES, CRYPT_VERIFYCONTEXT))
        throw std::runtime_error("CryptAcquireContext failed");

    if (!CryptCreateHash(hProv, CALG_SHA_256, 0, 0, &hHash)) {
        CryptReleaseContext(hProv, 0);
        throw std::runtime_error("CryptCreateHash failed");
    }

    if (!CryptHashData(hHash, AES_KEY, sizeof(AES_KEY), 0)) {
        CryptDestroyHash(hHash);
        CryptReleaseContext(hProv, 0);
        throw std::runtime_error("CryptHashData failed");
    }

    if (!CryptDeriveKey(hProv, CALG_AES_256, hHash, 0, &hKey)) {
        CryptDestroyHash(hHash);
        CryptReleaseContext(hProv, 0);
        throw std::runtime_error("CryptDeriveKey failed");
    }

    CryptDestroyHash(hHash);

    if (!CryptSetKeyParam(hKey, KP_IV, FIXED_IV, 0)) {
        CryptDestroyKey(hKey);
        CryptReleaseContext(hProv, 0);
        throw std::runtime_error("CryptSetKeyParam failed");
    }

    DWORD bufferLen = (DWORD)buffer.size();
    if (!CryptEncrypt(hKey, 0, TRUE, 0, buffer.data(), &len, bufferLen)) {
        CryptDestroyKey(hKey);
        CryptReleaseContext(hProv, 0);
        throw std::runtime_error("CryptEncrypt failed");
    }

    CryptDestroyKey(hKey);
    CryptReleaseContext(hProv, 0);

    return std::vector<BYTE>(buffer.begin(), buffer.begin() + len);
}

// AES decrypt
std::string aes_decrypt(const std::vector<BYTE>& encryptedData) {
    HCRYPTPROV hProv = NULL;
    HCRYPTKEY hKey = NULL;
    HCRYPTHASH hHash = NULL;

    std::vector<BYTE> buffer = encryptedData;
    DWORD len = (DWORD)buffer.size();

    if (!CryptAcquireContext(&hProv, NULL, NULL, PROV_RSA_AES, CRYPT_VERIFYCONTEXT))
        throw std::runtime_error("CryptAcquireContext failed");

    if (!CryptCreateHash(hProv, CALG_SHA_256, 0, 0, &hHash)) {
        CryptReleaseContext(hProv, 0);
        throw std::runtime_error("CryptCreateHash failed");
    }

    if (!CryptHashData(hHash, AES_KEY, sizeof(AES_KEY), 0)) {
        CryptDestroyHash(hHash);
        CryptReleaseContext(hProv, 0);
        throw std::runtime_error("CryptHashData failed");
    }

    if (!CryptDeriveKey(hProv, CALG_AES_256, hHash, 0, &hKey)) {
        CryptDestroyHash(hHash);
        CryptReleaseContext(hProv, 0);
        throw std::runtime_error("CryptDeriveKey failed");
    }

    CryptDestroyHash(hHash);

    if (!CryptSetKeyParam(hKey, KP_IV, FIXED_IV, 0)) {
        CryptDestroyKey(hKey);
        CryptReleaseContext(hProv, 0);
        throw std::runtime_error("CryptSetKeyParam failed");
    }

    if (!CryptDecrypt(hKey, 0, TRUE, 0, buffer.data(), &len)) {
        CryptDestroyKey(hKey);
        CryptReleaseContext(hProv, 0);
        throw std::runtime_error("CryptDecrypt failed");
    }

    CryptDestroyKey(hKey);
    CryptReleaseContext(hProv, 0);

    return std::string(buffer.begin(), buffer.begin() + len);
}

// JNI wrapper encrypt
jstring encrypt(JNIEnv* env, jstring plainTextJava) {
    const char* plainText = env->GetStringUTFChars(plainTextJava, NULL);
    jstring result = nullptr;
    try {
        std::vector<BYTE> encrypted = aes_encrypt(plainText);
        std::string encoded = base64_encode(encrypted.data(), (DWORD)encrypted.size());
        result = env->NewStringUTF(encoded.c_str());
    }
    catch (const std::exception& e) {
        MessageBoxA(NULL, e.what(), "Encrypt Error", MB_ICONERROR);
        result = env->NewStringUTF("");
    }
    env->ReleaseStringUTFChars(plainTextJava, plainText);
    return result;
}

// JNI wrapper decrypt
jstring decrypt(JNIEnv* env, jstring cipherTextJava) {
    const char* cipherText = env->GetStringUTFChars(cipherTextJava, NULL);
    jstring result = nullptr;
    try {
        std::vector<BYTE> decoded = base64_decode(cipherText);
        std::string decrypted = aes_decrypt(decoded);
        result = env->NewStringUTF(decrypted.c_str());
    }
    catch (const std::exception& e) {
        MessageBoxA(NULL, e.what(), "Decrypt Error", MB_ICONERROR);
        result = env->NewStringUTF("");
    }
    env->ReleaseStringUTFChars(cipherTextJava, cipherText);
    return result;
}
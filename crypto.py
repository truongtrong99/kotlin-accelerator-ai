#!/usr/bin/env python3
"""Encrypt/decrypt local.properties.sample using a shared password."""

import base64
import hashlib
import os
import sys
import getpass

# AES via cryptography lib if available, otherwise fallback to XOR-based
try:
    from cryptography.hazmat.primitives.ciphers.aead import AESGCM

    def encrypt_bytes(data: bytes, password: str) -> bytes:
        salt = os.urandom(16)
        key = hashlib.pbkdf2_hmac("sha256", password.encode(), salt, 100_000)
        nonce = os.urandom(12)
        ciphertext = AESGCM(key).encrypt(nonce, data, None)
        return base64.b64encode(salt + nonce + ciphertext)

    def decrypt_bytes(token: bytes, password: str) -> bytes:
        raw = base64.b64decode(token)
        salt, nonce, ciphertext = raw[:16], raw[16:28], raw[28:]
        key = hashlib.pbkdf2_hmac("sha256", password.encode(), salt, 100_000)
        return AESGCM(key).decrypt(nonce, ciphertext, None)

except ImportError:
    # Fallback: XOR with PBKDF2-derived key stream (no external deps)
    def _key_stream(password: str, salt: bytes, length: int) -> bytes:
        stream = b""
        i = 0
        while len(stream) < length:
            stream += hashlib.pbkdf2_hmac("sha256", password.encode(), salt + i.to_bytes(4, "big"), 100_000)
            i += 1
        return stream[:length]

    def encrypt_bytes(data: bytes, password: str) -> bytes:
        salt = os.urandom(16)
        ks = _key_stream(password, salt, len(data))
        ciphertext = bytes(a ^ b for a, b in zip(data, ks))
        # HMAC for integrity
        mac = hashlib.pbkdf2_hmac("sha256", password.encode(), salt + ciphertext, 1)
        return base64.b64encode(salt + mac + ciphertext)

    def decrypt_bytes(token: bytes, password: str) -> bytes:
        raw = base64.b64decode(token)
        salt, mac, ciphertext = raw[:16], raw[16:48], raw[48:]
        # Verify integrity
        expected = hashlib.pbkdf2_hmac("sha256", password.encode(), salt + ciphertext, 1)
        if mac != expected:
            raise ValueError("Wrong password or corrupted file")
        ks = _key_stream(password, salt, len(ciphertext))
        return bytes(a ^ b for a, b in zip(ciphertext, ks))


SOURCE = "local.properties.sample"
ENCRYPTED = "local.properties.sample.enc"


def encrypt():
    if not os.path.exists(SOURCE):
        print(f"Error: {SOURCE} not found")
        sys.exit(1)
    password = getpass.getpass("Password: ")
    confirm = getpass.getpass("Confirm: ")
    if password != confirm:
        print("Error: passwords don't match")
        sys.exit(1)
    with open(SOURCE, "rb") as f:
        data = f.read()
    with open(ENCRYPTED, "wb") as f:
        f.write(encrypt_bytes(data, password))
    print(f"Encrypted → {ENCRYPTED}")


def decrypt():
    if not os.path.exists(ENCRYPTED):
        print(f"Error: {ENCRYPTED} not found")
        sys.exit(1)
    password = getpass.getpass("Password: ")
    with open(ENCRYPTED, "rb") as f:
        token = f.read()
    try:
        data = decrypt_bytes(token, password)
    except Exception:
        print("Error: wrong password or corrupted file")
        sys.exit(1)
    with open(SOURCE, "wb") as f:
        f.write(data)
    print(f"Decrypted → {SOURCE}")


if __name__ == "__main__":
    if len(sys.argv) != 2 or sys.argv[1] not in ("encrypt", "decrypt"):
        print(f"Usage: python {sys.argv[0]} [encrypt|decrypt]")
        sys.exit(1)
    {"encrypt": encrypt, "decrypt": decrypt}[sys.argv[1]]()
